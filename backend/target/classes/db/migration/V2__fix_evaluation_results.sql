-- V2: Fix evaluation_results table to match entity
-- Drop and recreate with correct columns matching EvaluationResult entity

DROP TABLE IF EXISTS evaluation_results;

CREATE TABLE evaluation_results (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id      BIGINT,
    question        TEXT,
    expected_answer TEXT,
    generated_answer TEXT,
    evidence_count  INT,
    has_conflict    BOOLEAN DEFAULT FALSE,
    insufficient_evidence BOOLEAN DEFAULT FALSE,
    relevance_score        DOUBLE,
    factual_accuracy_score DOUBLE,
    citation_score         DOUBLE,
    evaluation_notes TEXT,
    run_id          VARCHAR(255),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_eval_patient (patient_id),
    INDEX idx_eval_created (created_at),
    INDEX idx_eval_run_id  (run_id)
) ENGINE=InnoDB;
