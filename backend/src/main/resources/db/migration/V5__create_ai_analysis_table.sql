-- AI Analysis Table (One-to-One with Submissions)
CREATE TABLE IF NOT EXISTS ai_analyses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    submission_id BIGINT NOT NULL UNIQUE,
    mistake_summary VARCHAR(500),
    explanation MEDIUMTEXT NOT NULL,
    failing_reason MEDIUMTEXT,
    corrected_code MEDIUMTEXT,
    optimized_approach MEDIUMTEXT,
    time_complexity VARCHAR(100),
    space_complexity VARCHAR(100),
    hints_json TEXT,
    model_used VARCHAR(100) NOT NULL,
    prompt_tokens INT,
    completion_tokens INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_analysis_submission FOREIGN KEY (submission_id) REFERENCES submissions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_ai_analysis_submission ON ai_analyses(submission_id);
CREATE INDEX idx_ai_analysis_created_at ON ai_analyses(created_at DESC);
