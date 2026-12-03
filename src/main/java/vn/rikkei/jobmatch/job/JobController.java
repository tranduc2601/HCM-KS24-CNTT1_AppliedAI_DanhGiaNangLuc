package vn.rikkei.jobmatch.job;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.rikkei.jobmatch.common.PageResponse;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    /** Chỉ liệt kê tin đang mở (OPEN), mới đăng trước. */
    @GetMapping
    public PageResponse<JobResponse> search(@RequestParam(required = false) String level,
                                            @RequestParam(required = false) String skill,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return jobService.search(level, skill, page, size);
    }

    @GetMapping("/stats")
    public JobStatsResponse getStats() {
        return jobService.getStats();
    }

    @GetMapping("/{id}")
    public JobResponse getById(@PathVariable Long id) {
        return jobService.getById(id);
    }
}
