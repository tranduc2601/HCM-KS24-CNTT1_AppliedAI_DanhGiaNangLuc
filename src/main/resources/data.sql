-- Dữ liệu mẫu. Khi chấm, bộ chấm dùng bộ dữ liệu khác cùng cấu trúc.
-- Ngày giờ tính tương đối so với lúc ứng dụng khởi động (DATEADD ... CURRENT_DATE).
INSERT INTO jobs (title, company, level, skills, salary_min, salary_max, status, posted_at) VALUES
  ('Thực tập sinh Java', 'Rikkei Soft', 'INTERN', 'Java,Spring Boot,SQL', 3000000, 5000000, 'OPEN', DATEADD(DAY, -2, CURRENT_DATE)),
  ('Fresher Frontend React', 'Pixel Studio', 'FRESHER', 'JavaScript,React,CSS', 8000000, 12000000, 'OPEN', DATEADD(DAY, -5, CURRENT_DATE)),
  ('Junior Backend Node.js', 'Cloud Nine', 'JUNIOR', 'Node.js,Express,MongoDB', 15000000, 22000000, 'OPEN', DATEADD(DAY, -1, CURRENT_DATE)),
  ('Middle DevOps', 'Rikkei Soft', 'MIDDLE', 'Docker,Kubernetes,AWS', 30000000, 45000000, 'CLOSED', DATEADD(DAY, -30, CURRENT_DATE)),
  ('Fresher Data Analyst', 'Insight Co', 'FRESHER', 'Python,SQL,Power BI', 9000000, 13000000, 'OPEN', DATEADD(DAY, -8, CURRENT_DATE));

INSERT INTO applications (job_id, candidate_email, status, applied_at) VALUES
  (1, 'an.nguyen@example.com', 'SUBMITTED', DATEADD(HOUR, -20, LOCALTIMESTAMP)),
  (2, 'an.nguyen@example.com', 'REVIEWING', DATEADD(HOUR, -50, LOCALTIMESTAMP)),
  (2, 'binh.tran@example.com', 'SUBMITTED', DATEADD(HOUR, -10, LOCALTIMESTAMP));
