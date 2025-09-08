package simpleSecurity.service;

import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import simpleSecurity.dto.dto.RoleResponse;
import simpleSecurity.dto.request.RoleRequest;
import simpleSecurity.entity.Role;
import simpleSecurity.mapper.RoleMapper;
import simpleSecurity.repository.PermissionRepository;
import simpleSecurity.repository.RoleRepository;

import java.util.HashSet;
import java.util.List;

@Service
@Data
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleService {
    RoleRepository roleRepository;
    RoleMapper roleMapper;
    PermissionRepository permissionRepository;

    public RoleResponse create(RoleRequest request){
        Role role = roleMapper.toEntity(request);
        if (request.getPermissionName() != null && !request.getPermissionName().isEmpty()) {
            var permissions = permissionRepository.findAllById(request.getPermissionName());
            role.setPermissions(new HashSet<>(permissions));
        } else {
            role.setPermissions(new HashSet<>());
        }
        return roleMapper.toDto(roleRepository.save(role));
    }
    public List<RoleResponse> getAll(){
        return roleRepository.findAll().stream()
                .map(roleMapper::toDto).toList();
    }

    public RoleResponse update(String roleName, RoleRequest request){
        Role role = roleRepository.findById(roleName).orElseThrow(()->new RuntimeException());
        roleMapper.update(request,role);
        var permissions = permissionRepository.findAllByNameIn(request.getPermissionName());
        role.setPermissions(new HashSet<>(permissions));
        return roleMapper.toDto(roleRepository.save(role));
    }
}
