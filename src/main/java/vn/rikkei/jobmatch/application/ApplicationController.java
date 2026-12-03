package vn.rikkei.jobmatch.application;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping("/api/jobs/{jobId}/applications")
    public ResponseEntity<ApplicationResponse> apply(@PathVariable Long jobId, @Valid @RequestBody ApplyRequest req) {
        ApplicationResponse res = applicationService.apply(jobId, req);
        return ResponseEntity.created(URI.create("/api/applications/" + res.id())).body(res);
    }

    @PatchMapping("/api/applications/{id}/status")
    public ApplicationResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest req) {
        return applicationService.updateStatus(id, req);
    }

    @GetMapping("/api/jobs/{jobId}/applications")
    public List<ApplicationResponse> listByJob(@PathVariable Long jobId,
                                               @RequestParam(required = false) String status) {
        return applicationService.listByJob(jobId, status);
    }
}
