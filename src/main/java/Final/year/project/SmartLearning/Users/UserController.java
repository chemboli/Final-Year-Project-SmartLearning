package Final.year.project.SmartLearning.Users;

import Final.year.project.SmartLearning.Users.UserService;
import Final.year.project.SmartLearning.dto.AdminCreateUserRequest;
import Final.year.project.SmartLearning.dto.ChangePasswordRequest;
import Final.year.project.SmartLearning.dto.UpdateUserRequest;
import Final.year.project.SmartLearning.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserResponse getCurrentUser() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userService.getUserByEmail(email);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MASTER','ADMIN')")
    public List<UserResponse> getAllUsers() {

        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MASTER','ADMIN')")
    public UserResponse getUser(
            @PathVariable UUID id) {

        return userService.getUser(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MASTER')")
    public void deleteUser(
            @PathVariable UUID id) {

        userService.deleteUser(id);
    }

    @PostMapping("/admin/create")
  @PreAuthorize("hasRole('MASTER')")
    public UserResponse createUserByAdmin(
            @RequestBody @Valid AdminCreateUserRequest request) {

        return userService.createUserByAdmin(request);
    }
    @PutMapping("/change-password/{email}")
    public String changePassword(
            @PathVariable String email,
            @RequestBody @Valid ChangePasswordRequest request) {

        userService.changePassword(email, request);

        return "Password changed successfully";
    }
    @PutMapping("/{email}")
    public UserResponse updateUser(
            @PathVariable String email,
            @RequestBody UpdateUserRequest request) {

        return userService.updateUser(email, request);
    }
    @GetMapping("/students")
    @PreAuthorize("hasAnyRole('MASTER','ADMIN')")
    public List<UserResponse> getStudents() {

        return userService.getUsersByRole(Role.STUDENT);
    }
    @GetMapping("/lecturers")
    @PreAuthorize("hasAnyRole('MASTER','ADMIN')")
    public List<UserResponse> getLecturers() {

        return userService.getUsersByRole(Role.LECTURER);
    }

}