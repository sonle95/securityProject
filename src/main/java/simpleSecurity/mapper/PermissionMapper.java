package simpleSecurity.mapper;

import org.mapstruct.Mapper;
import simpleSecurity.dto.dto.PermissionResponse;
import simpleSecurity.dto.request.PermissionRequest;
import simpleSecurity.entity.Permission;

@Mapper(componentModel = "spring")
public interface PermissionMapper {

    Permission toEntity(PermissionRequest request);
    PermissionResponse toDto(Permission permission);


}
