package Final.year.project.SmartLearning.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class SubmissionResponse {

    private UUID id;

    private UUID assignmentId;

    private String assignmentTitle;

    private UUID studentId;

    private String studentName;

    private String fileName;

    private String downloadUrl;

    private String comment;

    private boolean reviewed;

    private boolean late;

    private LocalDateTime submittedAt;

    private LocalDateTime reviewedAt;
}
