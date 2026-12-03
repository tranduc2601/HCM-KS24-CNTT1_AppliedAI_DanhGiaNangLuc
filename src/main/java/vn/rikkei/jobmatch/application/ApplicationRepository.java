package vn.rikkei.jobmatch.application;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<JobApplication, Long> {

    boolean existsByJobIdAndCandidateEmailIgnoreCase(Long jobId, String candidateEmail);

    List<JobApplication> findByJobIdOrderByAppliedAtAscIdAsc(Long jobId);
}
