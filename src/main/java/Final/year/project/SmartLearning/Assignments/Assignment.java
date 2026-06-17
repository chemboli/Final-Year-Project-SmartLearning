package Final.year.project.SmartLearning.Assignments;

import Final.year.project.SmartLearning.Courses.Course;
import Final.year.project.SmartLearning.Submissions.Submission;
import Final.year.project.SmartLearning.Users.User;
import jakarta.persistence.*;
import lombok.*;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String title;

    @Column(length = 5000)
    private String description;

    private LocalDateTime dueDate;

    private boolean published;

    private LocalDateTime createdAt;

    @ManyToOne
    private Course course;

    @ManyToOne
    private User lecturer;

    @OneToMany(
            mappedBy = "assignment",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Submission> submissions = new ArrayList<>();
}
