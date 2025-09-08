package simpleSecurity.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import simpleSecurity.dto.dto.RoleResponse;

import java.time.LocalDate;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserUpdateRequest {
    String username;
    String password;
    String firstName;
    String lastName;
    LocalDate dob;
    Set<String> roles;
}
