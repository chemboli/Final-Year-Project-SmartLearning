package Final.year.project.SmartLearning.Submissions;

import Final.year.project.SmartLearning.dto.CreateSubmissionRequest;
import Final.year.project.SmartLearning.dto.SubmissionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping(
            value = "/submit",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasRole('STUDENT')")
    public SubmissionResponse submit(
            @RequestPart("file") MultipartFile file,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @io.swagger.v3.oas.annotations.media.Content(
                            mediaType = "application/json",
                            schema = @io.swagger.v3.oas.annotations.media.Schema(
                                    implementation = CreateSubmissionRequest.class
                            )
                    )
            )
            @RequestPart("request") CreateSubmissionRequest request
    ) {
        return submissionService.submit(file, request);
    }

    @GetMapping("/assignment/{assignmentId}")
    @PreAuthorize("hasAnyRole('LECTURER','ADMIN','MASTER')")
    public List<SubmissionResponse> getAssignmentSubmissions(
            @PathVariable UUID assignmentId) {

        return submissionService.getAssignmentSubmissions(assignmentId);
    }

    @GetMapping("/assignment/{assignmentId}/mine")
    @PreAuthorize("hasRole('STUDENT')")
    public List<SubmissionResponse> getMySubmissions(
            @PathVariable UUID assignmentId) {

        return submissionService.getMySubmissions(assignmentId);
    }

    @PutMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('LECTURER','ADMIN','MASTER')")
    public SubmissionResponse markReviewed(
            @PathVariable UUID id) {

        return submissionService.markReviewed(id);
    }
}
