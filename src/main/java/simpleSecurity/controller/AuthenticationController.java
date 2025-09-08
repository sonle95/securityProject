package simpleSecurity.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import simpleSecurity.dto.dto.ApiResponse;
import simpleSecurity.dto.dto.AuthenticationResponse;
import simpleSecurity.dto.dto.UserResponse;
import simpleSecurity.dto.request.AuthenticationRequest;
import simpleSecurity.dto.request.RefreshTokenRequest;
import simpleSecurity.dto.request.UserRegistrationRequest;
import simpleSecurity.service.AuthenticationService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
@Slf4j
public class AuthenticationController {

    AuthenticationService authenticationService;

    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@Valid @RequestBody UserRegistrationRequest request) {
        log.info("Registration request for username: {}", request.getUsername());

        UserResponse userResponse = authenticationService.register(request);

        return ApiResponse.<UserResponse>builder()
                .code(1000)
                .message("User registered successfully")
                .result(userResponse)
                .build();
    }

    @PostMapping("/login")
    public ApiResponse<AuthenticationResponse> authenticate(@Valid @RequestBody AuthenticationRequest request) {
        log.info("Authentication request for username: {}", request.getUsername());

        AuthenticationResponse authResponse = authenticationService.authenticate(request);

        return ApiResponse.<AuthenticationResponse>builder()
                .code(1000)
                .message("Authentication successful")
                .result(authResponse)
                .build();
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthenticationResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("Token refresh request");

        AuthenticationResponse authResponse = authenticationService.refreshToken(request);

        return ApiResponse.<AuthenticationResponse>builder()
                .code(1000)
                .message("Token refreshed successfully")
                .result(authResponse)
                .build();
    }

    @PostMapping("/logout")
    public ApiResponse<String> logout(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("Logout request");

        authenticationService.logout(request.getRefreshToken());

        return ApiResponse.<String>builder()
                .code(1000)
                .message("Logout successful")
                .result("User logged out successfully")
                .build();
    }

    @PostMapping("/logout-all")
    public ApiResponse<String> logoutAllDevices(Authentication authentication) {
        log.info("Logout all devices request for user: {}", authentication.getName());

        authenticationService.logoutAllDevices(authentication.getName());

        return ApiResponse.<String>builder()
                .code(1000)
                .message("Logout from all devices successful")
                .result("User logged out from all devices successfully")
                .build();
    }

    @GetMapping("/me")
    public ApiResponse<String> getCurrentUser(Authentication authentication) {
        return ApiResponse.<String>builder()
                .code(1000)
                .message("Current user info")
                .result("Hello " + authentication.getName())
                .build();
    }

}
