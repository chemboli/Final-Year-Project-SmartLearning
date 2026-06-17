package Final.year.project.SmartLearning.Assignments;

import Final.year.project.SmartLearning.Courses.Course;
import Final.year.project.SmartLearning.Courses.CourseRepository;
import Final.year.project.SmartLearning.Submissions.Submission;
import Final.year.project.SmartLearning.Submissions.SubmissionRepository;
import Final.year.project.SmartLearning.Users.User;
import Final.year.project.SmartLearning.Users.UserRepository;
import Final.year.project.SmartLearning.dto.AssignmentResponse;
import Final.year.project.SmartLearning.dto.CreateAssignmentRequest;
import Final.year.project.SmartLearning.dto.UpdateAssignmentRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final SubmissionRepository submissionRepository;

    public AssignmentResponse createAssignment(CreateAssignmentRequest request) {

        User user = currentUser();

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found"));

        checkLecturerOwnsCourse(user, course);

        Assignment assignment = Assignment.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .dueDate(request.getDueDate())
                .published(request.isPublished())
                .course(course)
                .lecturer(user)
                .createdAt(LocalDateTime.now())
                .build();

        assignment = assignmentRepository.save(assignment);

        return toResponse(assignment, user);
    }

    public List<AssignmentResponse> getCourseAssignments(UUID courseId) {

        User user = currentUser();
        boolean isStudent = user.getRole().name().equals("STUDENT");

        List<Assignment> assignments = isStudent
                ? assignmentRepository.findByCourseIdAndPublishedTrue(courseId)
                : assignmentRepository.findByCourseId(courseId);

        return assignments.stream()
                .sorted(Comparator.comparing(Assignment::getDueDate))
                .map(a -> toResponse(a, user))
                .toList();
    }

    public AssignmentResponse getAssignment(UUID id) {

        User user = currentUser();

        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        return toResponse(assignment, user);
    }

    public AssignmentResponse updateAssignment(UUID id, UpdateAssignmentRequest request) {

        User user = currentUser();

        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        checkLecturerOwnsCourse(user, assignment.getCourse());

        if (request.getTitle() != null) {
            assignment.setTitle(request.getTitle());
        }

        if (request.getDescription() != null) {
            assignment.setDescription(request.getDescription());
        }

        if (request.getDueDate() != null) {
            assignment.setDueDate(request.getDueDate());
        }

        if (request.getPublished() != null) {
            assignment.setPublished(request.getPublished());
        }

        assignment = assignmentRepository.save(assignment);

        return toResponse(assignment, user);
    }
    @Transactional
    public void deleteAssignment(UUID id) {

        User user = currentUser();

        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        checkLecturerOwnsCourse(user, assignment.getCourse());

        assignmentRepository.delete(assignment);
    }

    // ---- helpers -----------------------------------------------------------

    private User currentUser() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void checkLecturerOwnsCourse(User user, Course course) {

        boolean isLecturer = user.getRole().name().equals("LECTURER");

        if (isLecturer && !course.getLecturer().getId().equals(user.getId())) {
            throw new RuntimeException("You are not assigned to this course");
        }
    }

    private AssignmentResponse toResponse(Assignment assignment, User currentUser) {

        boolean overdue = assignment.getDueDate() != null
                && LocalDateTime.now().isAfter(assignment.getDueDate());

        AssignmentResponse.AssignmentResponseBuilder builder = AssignmentResponse.builder()
                .id(assignment.getId())
                .title(assignment.getTitle())
                .description(assignment.getDescription())
                .dueDate(assignment.getDueDate())
                .published(assignment.isPublished())
                .overdue(overdue)
                .courseId(assignment.getCourse().getId())
                .courseCode(assignment.getCourse().getCourseCode())
                .courseTitle(assignment.getCourse().getTitle())
                .lecturerName(
                        assignment.getLecturer().getFirstName() + " " +
                        assignment.getLecturer().getLastName()
                )
                .createdAt(assignment.getCreatedAt());

        boolean isStudent = currentUser.getRole().name().equals("STUDENT");

        if (isStudent) {
            List<Submission> mine = submissionRepository
                    .findByAssignmentIdAndStudentIdOrderBySubmittedAtDesc(
                            assignment.getId(), currentUser.getId());

            String status = "NOT_SUBMITTED";

            if (!mine.isEmpty()) {
                status = mine.get(0).isReviewed() ? "REVIEWED" : "SUBMITTED";
            }

            builder.mySubmissionStatus(status);
        } else {
            builder.submissionCount(
                    (int) submissionRepository.countByAssignmentId(assignment.getId())
            );
        }

        return builder.build();
    }
}
