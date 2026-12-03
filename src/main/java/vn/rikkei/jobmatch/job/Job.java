package vn.rikkei.jobmatch.job;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String company;

    /** INTERN, FRESHER, JUNIOR, MIDDLE */
    private String level;

    /** Danh sách kỹ năng, phân cách bằng dấu phẩy, ví dụ "Java,Spring Boot,SQL" */
    private String skills;

    @Column(name = "salary_min")
    private Long salaryMin;

    @Column(name = "salary_max")
    private Long salaryMax;

    /** OPEN, CLOSED */
    private String status;

    @Column(name = "posted_at")
    private LocalDate postedAt;

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getCompany() { return company; }
    public String getLevel() { return level; }
    public String getSkills() { return skills; }
    public Long getSalaryMin() { return salaryMin; }
    public Long getSalaryMax() { return salaryMax; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getPostedAt() { return postedAt; }
}
