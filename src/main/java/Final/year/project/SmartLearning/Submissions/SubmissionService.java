package Final.year.project.SmartLearning.Submissions;

import Final.year.project.SmartLearning.Assignments.Assignment;
import Final.year.project.SmartLearning.Assignments.AssignmentRepository;
import Final.year.project.SmartLearning.Enrollments.EnrollmentRepository;
import Final.year.project.SmartLearning.Users.User;
import Final.year.project.SmartLearning.Users.UserRepository;
import Final.year.project.SmartLearning.dto.CreateSubmissionRequest;
import Final.year.project.SmartLearning.dto.SubmissionResponse;
import Final.year.project.SmartLearning.storage.MinioService;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final MinioService minioService;

    @Qualifier("publicMinioClient")
    private final MinioClient publicMinioClient;

    public SubmissionResponse submit(MultipartFile file, CreateSubmissionRequest request) {

        User student = currentUser();

        Assignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        boolean isStudent = student.getRole().name().equals("STUDENT");

        if (!isStudent) {
            throw new RuntimeException("Only students can submit assignments");
        }

        boolean enrolled = enrollmentRepository
                .findByStudentIdAndCourseId(student.getId(), assignment.getCourse().getId())
                .isPresent();

        if (!enrolled) {
            throw new RuntimeException("You must be enrolled in this course to submit");
        }

        String objectName = minioService.uploadFile(
                file,
                "submissions/" + assignment.getCourse().getCourseCode() + "/" + assignment.getId()
        );

        Submission submission = Submission.builder()
                .fileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .objectName(objectName)
                .comment(request.getComment())
                .reviewed(false)
                .submittedAt(LocalDateTime.now())
                .assignment(assignment)
                .student(student)
                .build();

        submission = submissionRepository.save(submission);

        return toResponse(submission);
    }

    /** All submissions for an assignment, most recent first — lecturer/admin view. */
    public List<SubmissionResponse> getAssignmentSubmissions(UUID assignmentId) {

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        checkLecturerOwnsCourse(currentUser(), assignment);

        return submissionRepository
                .findByAssignmentIdOrderBySubmittedAtDesc(assignmentId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /** The current student's own submission history for one assignment, most recent first. */
    public List<SubmissionResponse> getMySubmissions(UUID assignmentId) {

        User student = currentUser();

        return submissionRepository
                .findByAssignmentIdAndStudentIdOrderBySubmittedAtDesc(assignmentId, student.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public SubmissionResponse markReviewed(UUID submissionId) {

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));

        checkLecturerOwnsCourse(currentUser(), submission.getAssignment());

        submission.setReviewed(true);
        submission.setReviewedAt(LocalDateTime.now());

        submission = submissionRepository.save(submission);

        return toResponse(submission);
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

    private void checkLecturerOwnsCourse(User user, Assignment assignment) {

        boolean isLecturer = user.getRole().name().equals("LECTURER");

        if (isLecturer && !assignment.getCourse().getLecturer().getId().equals(user.getId())) {
            throw new RuntimeException("You are not assigned to this course");
        }
    }

    private String generateUrl(String objectName) {
        try {
            return publicMinioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket("smartlearning")
                            .object(objectName)
                            .method(Method.GET)
                            .expiry(7, TimeUnit.DAYS)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private SubmissionResponse toResponse(Submission submission) {

        Assignment assignment = submission.getAssignment();

        boolean late = assignment.getDueDate() != null
                && submission.getSubmittedAt().isAfter(assignment.getDueDate());

        return SubmissionResponse.builder()
                .id(submission.getId())
                .assignmentId(assignment.getId())
                .assignmentTitle(assignment.getTitle())
                .studentId(submission.getStudent().getId())
                .studentName(
                        submission.getStudent().getFirstName() + " " +
                        submission.getStudent().getLastName()
                )
                .fileName(submission.getFileName())
                .downloadUrl(generateUrl(submission.getObjectName()))
                .comment(submission.getComment())
                .reviewed(submission.isReviewed())
                .late(late)
                .submittedAt(submission.getSubmittedAt())
                .reviewedAt(submission.getReviewedAt())
                .build();
    }
}
