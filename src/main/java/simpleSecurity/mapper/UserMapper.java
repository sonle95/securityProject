package simpleSecurity.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import simpleSecurity.dto.dto.UserResponse;
import simpleSecurity.dto.request.UserRequest;
import simpleSecurity.dto.request.UserUpdateRequest;
import simpleSecurity.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toDto(User user);
    User toEntity(UserRequest request);

    @Mapping(target = "roles", ignore = true)
    void update(UserUpdateRequest request, @MappingTarget User user);
}
