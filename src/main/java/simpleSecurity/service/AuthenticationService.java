package simpleSecurity.service;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import simpleSecurity.dto.dto.AuthenticationResponse;
import simpleSecurity.dto.dto.UserResponse;
import simpleSecurity.dto.request.AuthenticationRequest;
import simpleSecurity.dto.request.RefreshTokenRequest;
import simpleSecurity.dto.request.UserRegistrationRequest;
import simpleSecurity.entity.RefreshToken;
import simpleSecurity.entity.User;
import simpleSecurity.enums.ErrorCode;
import simpleSecurity.exception.AppException;
import simpleSecurity.mapper.RegistrationMapper;
import simpleSecurity.mapper.UserMapper;
import simpleSecurity.repository.RefreshTokenRepository;
import simpleSecurity.repository.RoleRepository;
import simpleSecurity.repository.UserRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashSet;
import java.util.StringJoiner;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationService {
        UserRepository userRepository;
        PasswordEncoder passwordEncoder;
        RegistrationMapper registrationMapper;
        UserMapper userMapper;
        RoleRepository roleRepository;
        RefreshTokenRepository refreshTokenRepository;


    @Value("${jwt.signer.key}")
    @NonFinal
    String signerKey;

    @Value("${jwt.expiration.hours:1}")
    @NonFinal
    int tokenExpirationHours;

    @Value("${jwt.refresh-token.expiration.days:30}")
    @NonFinal
    int refreshTokenExpirationDays;

    @Value("${jwt.issuer:your-app.com}")
    @NonFinal
    String tokenIssuer;

    @Value("${jwt.access-token.expiration.hours:1}")
    @NonFinal
    int accessTokenExpirationHours;

    private static final int MAX_REFRESH_TOKENS_PER_USER = 5;

    public UserResponse register(UserRegistrationRequest request){
        if(userRepository.existsByUsername(request.getUsername())){
            throw new AppException(ErrorCode.USER_EXISTED);
        }
        if(userRepository.existsByEmail(request.getEmail())){
            throw new AppException(ErrorCode.EMAIL_EXISTED);

        }
        User user = registrationMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        if (request.getRoles() != null && !request.getRoles().isEmpty()){
            var roles = roleRepository.findAllByNameIn(request.getRoles());
            user.setRoles(new HashSet<>(roles));}
        return userMapper.toDto(userRepository.save(user));
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request){
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(()->new RuntimeException(ErrorCode.USER_NOT_EXISTED.getMessage()));

        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());

        if(!authenticated){
            throw  new RuntimeException();
        }

        cleanupRefreshTokens(user);

        var token = generateToken(user);

        String refreshToken = generateRefreshToken(user);

        return AuthenticationResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .expiresIn(tokenExpirationHours * 3600L)
                .tokenType("Bearer")
                .authenticated(true)
                .build();
    }

    @Transactional
    public AuthenticationResponse refreshToken(RefreshTokenRequest request){
        RefreshToken refreshToken = refreshTokenRepository.findByTokenAndIsRevokedFalse(request.getRefreshToken())
                .orElseThrow(()->new AppException(ErrorCode.INVALID_REFRESH_TOKEN));

        if(refreshToken.isExpired()){
            throw new AppException(ErrorCode.REFRESH_TOKEN_EXPIRED);
        }

        User user = refreshToken.getUser();

        String newToken = generateToken(user);
        String newRefreshToken = generateRefreshToken(user);

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
        return AuthenticationResponse.builder()
                .authenticated(true)
                .expiresIn(accessTokenExpirationHours * 3600L)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .token(newToken)
                .build();
    }

    public void logout(String refreshTokenValue){

        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(()->new AppException(ErrorCode.INVALID_REFRESH_TOKEN));
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);


    }

    @Transactional
    public void logoutAllDevices(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        refreshTokenRepository.revokeAllTokensByUser(user);
    }

    private String generateRefreshToken(User user) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(LocalDate.now().plusDays(refreshTokenExpirationDays));
        refreshTokenRepository.save(refreshToken);
        return refreshToken.getToken();
    }

    public String generateToken(User user){
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUsername())
                .issuer(tokenIssuer)
                .issueTime(new Date())
                .expirationTime(Date.from(Instant.now().plus(tokenExpirationHours, ChronoUnit.HOURS)))
                .claim("scope", buildScope(user))
                .claim("userId", user.getId())
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
        JWSObject jwsObject =new JWSObject(header,payload);
        try {

            jwsObject.sign(new MACSigner(signerKey.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException(e);
        }
    }

    private  String buildScope(User user){
        StringJoiner stringJoiner = new StringJoiner(" ");
        if(!CollectionUtils.isEmpty(user.getRoles()))
            user.getRoles().forEach(role -> {
                stringJoiner.add("ROLE_" + role.getName());
                if(!CollectionUtils.isEmpty(role.getPermissions()))
                    role.getPermissions().forEach(permission ->
                            stringJoiner.add(permission.getName()));

            });

        return stringJoiner.toString();

    }

    private void cleanupRefreshTokens(User user) {
        long activeTokenCount = refreshTokenRepository.countActiveTokensByUser(user);

        if (activeTokenCount >= MAX_REFRESH_TOKENS_PER_USER) {
            refreshTokenRepository.revokeAllTokensByUser(user);
        }
    }

    @Transactional
    public void cleanupExpiredTokens() {
        refreshTokenRepository.deleteExpiredTokens(LocalDate.now());
    }

}
