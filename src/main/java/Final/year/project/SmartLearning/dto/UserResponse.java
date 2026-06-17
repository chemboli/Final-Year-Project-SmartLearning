package Final.year.project.SmartLearning.dto;

import Final.year.project.SmartLearning.Users.Role;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class UserResponse {

    private UUID id;

    private String firstName;

    private String lastName;

    private String email;

    private String matricule;

    private Role role;

    private boolean enabled;
}