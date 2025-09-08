package simpleSecurity.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import simpleSecurity.dto.request.UserRegistrationRequest;
import simpleSecurity.entity.User;

@Mapper(componentModel = "spring")
public interface RegistrationMapper {

    @Mapping(target = "roles", ignore = true)
    User toEntity(UserRegistrationRequest request);
}
