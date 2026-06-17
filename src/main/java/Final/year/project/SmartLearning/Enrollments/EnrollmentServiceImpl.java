package Final.year.project.SmartLearning.Enrollments;

import Final.year.project.SmartLearning.Courses.Course;
import Final.year.project.SmartLearning.Courses.CourseRepository;
import Final.year.project.SmartLearning.Users.Role;
import Final.year.project.SmartLearning.Users.User;
import Final.year.project.SmartLearning.Users.UserRepository;
import Final.year.project.SmartLearning.dto.EnrollRequest;
import Final.year.project.SmartLearning.dto.EnrollmentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl
        implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Override
    public EnrollmentResponse enrollStudent(
            EnrollRequest request) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Student not found"));

        if (student.getRole() != Role.STUDENT) {
            throw new RuntimeException(
                    "Only students can enroll");
        }

        Course course = courseRepository
                .findById(request.getCourseId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Course not found"));

        if (enrollmentRepository
                .findByStudentIdAndCourseId(
                        student.getId(),
                        course.getId())
                .isPresent()) {

            throw new RuntimeException(
                    "Already enrolled");
        }

        Enrollment enrollment =
                Enrollment.builder()
                        .student(student)
                        .course(course)
                        .enrolledAt(
                                LocalDateTime.now())
                        .active(true)
                        .build();

        enrollment =
                enrollmentRepository
                        .save(enrollment);

        return mapToResponse(enrollment);
    }

    @Override
    public List<EnrollmentResponse> getMyCourses() {

        String email =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        User student = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Student not found"));

        return enrollmentRepository
                .findByStudentId(student.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<EnrollmentResponse>
    getEnrollmentsByStudent(UUID studentId) {

        return enrollmentRepository
                .findByStudentId(studentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<EnrollmentResponse>
    getEnrollmentsByCourse(UUID courseId) {

        return enrollmentRepository
                .findByCourseId(courseId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public void removeEnrollment(UUID enrollmentId) {

        enrollmentRepository
                .deleteById(enrollmentId);
    }

    @Override
    public void unenrollStudent(UUID courseId) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User student = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Student not found"));

        Enrollment enrollment = enrollmentRepository
                .findByStudentIdAndCourseId(
                        student.getId(),
                        courseId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Enrollment not found"));

        enrollmentRepository.delete(enrollment);
    }

    @Override
    public boolean isEnrolled(UUID courseId) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User student = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Student not found"));

        return enrollmentRepository
                .findByStudentIdAndCourseId(
                        student.getId(),
                        courseId)
                .isPresent();
    }

    private EnrollmentResponse mapToResponse(
            Enrollment enrollment) {

        return EnrollmentResponse.builder()
                .id(enrollment.getId())
                .studentId(
                        enrollment.getStudent().getId())
                .studentName(
                        enrollment.getStudent()
                                .getFirstName()
                                + " "
                                + enrollment.getStudent()
                                .getLastName())
                .courseId(
                        enrollment.getCourse().getId())
                .courseCode(
                        enrollment.getCourse()
                                .getCourseCode())
                .courseTitle(
                        enrollment.getCourse()
                                .getTitle())
                .enrolledAt(
                        enrollment.getEnrolledAt())
                .active(
                        enrollment.isActive())
                .build();
    }
}