package simpleSecurity.service;

import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import simpleSecurity.dto.dto.PermissionResponse;
import simpleSecurity.dto.request.PermissionRequest;
import simpleSecurity.entity.Permission;
import simpleSecurity.mapper.PermissionMapper;
import simpleSecurity.repository.PermissionRepository;

import java.util.List;

@Service
@Data
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PermissionService {
    PermissionRepository permissionRepository;
    PermissionMapper permissionMapper;

    public PermissionResponse create(PermissionRequest request){
        Permission permission = permissionMapper.toEntity(request);
        return permissionMapper.toDto(permissionRepository.save(permission));
    }

    public List<PermissionResponse> getAll(){
        return permissionRepository.findAll().stream()
                .map(permissionMapper::toDto).toList();
    }

    public void delete(String permissionName){
        Permission permission = permissionRepository.findById(permissionName)
                .orElseThrow(()-> new RuntimeException());
        permissionRepository.deleteById(permission.getName());
    }
}
