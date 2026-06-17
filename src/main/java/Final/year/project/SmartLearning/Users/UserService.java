package Final.year.project.SmartLearning.Users;

import Final.year.project.SmartLearning.dto.AdminCreateUserRequest;
import Final.year.project.SmartLearning.dto.ChangePasswordRequest;
import Final.year.project.SmartLearning.dto.UpdateUserRequest;
import Final.year.project.SmartLearning.dto.UserResponse;

import java.util.List;
import java.util.UUID;

public interface UserService {

    UserResponse getUser(UUID id);

    UserResponse getUserByEmail(String email);

    List<UserResponse> getAllUsers();

    void deleteUser(UUID id);

    UserResponse createUserByAdmin(AdminCreateUserRequest request);
    void changePassword(String email, ChangePasswordRequest request);
    UserResponse updateUser(String email, UpdateUserRequest request);
    List<UserResponse> getUsersByRole(Role role);
}