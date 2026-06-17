package Final.year.project.SmartLearning.Submissions;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SubmissionRepository extends JpaRepository<Submission, UUID> {

    List<Submission> findByAssignmentIdOrderBySubmittedAtDesc(UUID assignmentId);

    List<Submission> findByAssignmentIdAndStudentIdOrderBySubmittedAtDesc(UUID assignmentId, UUID studentId);

    List<Submission> findByStudentIdOrderBySubmittedAtDesc(UUID studentId);

    long countByAssignmentId(UUID assignmentId);

    long countByAssignmentIdAndStudentId(UUID assignmentId, UUID studentId);
}
