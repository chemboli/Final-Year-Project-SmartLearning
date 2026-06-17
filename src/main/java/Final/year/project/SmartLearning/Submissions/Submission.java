package Final.year.project.SmartLearning.Submissions;

import Final.year.project.SmartLearning.Assignments.Assignment;
import Final.year.project.SmartLearning.Users.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "submissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String fileName;

    private String objectName; // MinIO file path

    private String contentType;

    private long fileSize;

    @Column(length = 2000)
    private String comment; // optional note from the student

    private boolean reviewed;

    private LocalDateTime submittedAt;

    private LocalDateTime reviewedAt;

    @ManyToOne
    private Assignment assignment;

    @ManyToOne
    private User student;
}
