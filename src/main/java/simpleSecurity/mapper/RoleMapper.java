package simpleSecurity.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import simpleSecurity.dto.dto.RoleResponse;
import simpleSecurity.dto.request.RoleRequest;
import simpleSecurity.entity.Permission;
import simpleSecurity.entity.Role;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    @Mapping(target = "permissions", ignore = true)
    simpleSecurity.entity.Role toEntity(RoleRequest request);

    @Mapping(target = "permissions", source = "permissions")
    RoleResponse toDto(Role role);

    @Mapping(target = "permissions", ignore = true)
    void update(RoleRequest request, @MappingTarget Role role);

    default Set<String> mapPermission(Set<Permission> permissions){
        if(permissions == null) return null;
        return permissions.stream()
                .map(permission -> permission.getName()).collect(Collectors.toSet());
    }
}
