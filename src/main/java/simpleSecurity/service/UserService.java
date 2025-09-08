package simpleSecurity.service;

import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import simpleSecurity.dto.dto.UserResponse;
import simpleSecurity.dto.request.UserRequest;
import simpleSecurity.dto.request.UserUpdateRequest;
import simpleSecurity.entity.User;
import simpleSecurity.enums.Role;
import simpleSecurity.mapper.UserMapper;
import simpleSecurity.repository.RoleRepository;
import simpleSecurity.repository.UserRepository;

import java.util.HashSet;
import java.util.List;

@Service
@Data
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserService {
    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;
    RoleRepository roleRepository;

    public UserResponse createUser(UserRequest request){
        if(userRepository.existsByUsername(request.getUsername())){
            throw new RuntimeException();
        }
        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        HashSet<String> roles = new HashSet<>();
        roles.add(Role.USER.name());
        return userMapper.toDto(userRepository.save(user));
    }

    public List<UserResponse> getAll(){
        return userRepository.findAll().stream()
                .map(userMapper::toDto).toList();
    }

    public UserResponse update(Long userId, UserUpdateRequest request){
        User user = userRepository.findById(userId)
                .orElseThrow(()->new RuntimeException());
        userMapper.update(request, user);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        if (request.getRoles() != null && !request.getRoles().isEmpty()){
            var roles = roleRepository.findAllByNameIn(request.getRoles());
        user.setRoles(new HashSet<>(roles));}
        return userMapper.toDto(userRepository.save(user));
    }

}
