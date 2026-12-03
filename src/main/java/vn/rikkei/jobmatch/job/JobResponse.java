package vn.rikkei.jobmatch.job;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public record JobResponse(Long id, String title, String company, String level, List<String> skills,
                          Long salaryMin, Long salaryMax, String status, LocalDate postedAt) {

    public static JobResponse from(Job j) {
        List<String> sk = Arrays.stream(j.getSkills().split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
        return new JobResponse(j.getId(), j.getTitle(), j.getCompany(), j.getLevel(), sk,
                j.getSalaryMin(), j.getSalaryMax(), j.getStatus(), j.getPostedAt());
    }
}
