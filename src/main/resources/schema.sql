-- Lược đồ JobMatch (H2 chế độ MySQL). Chạy lại mỗi lần ứng dụng khởi động.
DROP TABLE IF EXISTS applications;
DROP TABLE IF EXISTS jobs;

CREATE TABLE jobs (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(200) NOT NULL,
    company    VARCHAR(150) NOT NULL,
    level      VARCHAR(10)  NOT NULL,
    skills     VARCHAR(300) NOT NULL,
    salary_min BIGINT       NOT NULL,
    salary_max BIGINT       NOT NULL,
    status     VARCHAR(10)  NOT NULL,
    posted_at  DATE         NOT NULL
);

CREATE TABLE applications (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id          BIGINT       NOT NULL,
    candidate_email VARCHAR(150) NOT NULL,
    status          VARCHAR(10)  NOT NULL,
    applied_at      TIMESTAMP    NOT NULL,
    CONSTRAINT fk_app_job FOREIGN KEY (job_id) REFERENCES jobs (id)
);
