package Final.year.project.SmartLearning.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class AssignmentResponse {

    private UUID id;

    private String title;

    private String description;

    private LocalDateTime dueDate;

    private boolean published;

    private boolean overdue;

    private UUID courseId;

    private String courseCode;

    private String courseTitle;

    private String lecturerName;

    private LocalDateTime createdAt;

    // Populated for the current student only, null/omitted for lecturer/admin views
    private String mySubmissionStatus; // "NOT_SUBMITTED" | "SUBMITTED" | "REVIEWED"

    private Integer submissionCount; // populated for lecturer/admin views
}
