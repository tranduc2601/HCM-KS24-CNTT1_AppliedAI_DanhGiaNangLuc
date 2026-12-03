package vn.rikkei.jobmatch.application;

import java.time.LocalDateTime;

public record ApplicationResponse(Long id, Long jobId, String jobTitle, String candidateEmail, String status,
                                  LocalDateTime appliedAt) {

    /** Gọi trong transaction: job là LAZY. */
    public static ApplicationResponse from(JobApplication a) {
        return new ApplicationResponse(a.getId(), a.getJob().getId(), a.getJob().getTitle(), a.getCandidateEmail(),
                a.getStatus(), a.getAppliedAt());
    }
}
