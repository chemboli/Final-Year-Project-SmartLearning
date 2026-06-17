package Final.year.project.SmartLearning.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CreateAssignmentRequest {

    private UUID courseId;

    private String title;

    private String description;

    private LocalDateTime dueDate;

    private boolean published;
}
