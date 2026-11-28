-- Clinical QA Database Schema
-- V1: Initial schema creation

-- ============================================================
-- PATIENTS
-- ============================================================
CREATE TABLE IF NOT EXISTS patients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    synthea_id VARCHAR(100) UNIQUE NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    birth_date DATE,
    gender VARCHAR(20),
    race VARCHAR(100),
    ethnicity VARCHAR(100),
    address VARCHAR(500),
    city VARCHAR(100),
    state VARCHAR(50),
    zip VARCHAR(20),
    county VARCHAR(100),
    birth_place VARCHAR(500),
    marital_status VARCHAR(20),
    drivers_license VARCHAR(50),
    passport_number VARCHAR(50),
    ssn VARCHAR(20),
    income DECIMAL(12,2),
    healthcare_expenses DECIMAL(12,2),
    healthcare_coverage DECIMAL(12,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_patients_synthea_id (synthea_id),
    INDEX idx_patients_last_name (last_name),
    INDEX idx_patients_birth_date (birth_date)
) ENGINE=InnoDB;

-- ============================================================
-- ENCOUNTERS
-- ============================================================
CREATE TABLE IF NOT EXISTS encounters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    synthea_id VARCHAR(100) UNIQUE,
    patient_id BIGINT NOT NULL,
    encounter_class VARCHAR(100),
    encounter_code VARCHAR(50),
    encounter_description VARCHAR(500),
    start_date DATETIME,
    stop_date DATETIME,
    organization VARCHAR(500),
    provider VARCHAR(500),
    payer VARCHAR(500),
    base_encounter_cost DECIMAL(12,2),
    total_claim_cost DECIMAL(12,2),
    payer_coverage DECIMAL(12,2),
    reason_code VARCHAR(50),
    reason_description VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    INDEX idx_encounters_patient (patient_id),
    INDEX idx_encounters_start_date (start_date)
) ENGINE=InnoDB;

-- ============================================================
-- CONDITIONS / DIAGNOSES
-- ============================================================
CREATE TABLE IF NOT EXISTS conditions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    encounter_id BIGINT,
    snomed_code VARCHAR(50),
    condition_description VARCHAR(500),
    start_date DATE,
    stop_date DATE,
    status VARCHAR(50) DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (encounter_id) REFERENCES encounters(id) ON DELETE SET NULL,
    INDEX idx_conditions_patient (patient_id),
    INDEX idx_conditions_start_date (start_date),
    UNIQUE KEY uq_condition (patient_id, snomed_code, start_date)
) ENGINE=InnoDB;

-- ============================================================
-- MEDICATIONS
-- ============================================================
CREATE TABLE IF NOT EXISTS medications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    encounter_id BIGINT,
    rxnorm_code VARCHAR(50),
    medication_description VARCHAR(1000),
    start_date DATE,
    stop_date DATE,
    status VARCHAR(50) DEFAULT 'active',
    base_cost DECIMAL(12,2),
    payer_coverage DECIMAL(12,2),
    dispenses INT,
    total_cost DECIMAL(12,2),
    reason_code VARCHAR(50),
    reason_description VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (encounter_id) REFERENCES encounters(id) ON DELETE SET NULL,
    INDEX idx_medications_patient (patient_id),
    INDEX idx_medications_start_date (start_date),
    UNIQUE KEY uq_medication (patient_id, rxnorm_code, start_date)
) ENGINE=InnoDB;

-- ============================================================
-- OBSERVATIONS / LAB RESULTS
-- ============================================================
CREATE TABLE IF NOT EXISTS observations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    encounter_id BIGINT,
    loinc_code VARCHAR(50),
    observation_description VARCHAR(500),
    observation_value VARCHAR(500),
    observation_value_numeric DOUBLE,
    unit VARCHAR(100),
    observation_type VARCHAR(100),
    observation_date DATETIME,
    is_abnormal BOOLEAN DEFAULT FALSE,
    reference_range_low DOUBLE,
    reference_range_high DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (encounter_id) REFERENCES encounters(id) ON DELETE SET NULL,
    INDEX idx_observations_patient (patient_id),
    INDEX idx_observations_date (observation_date),
    INDEX idx_observations_loinc (loinc_code),
    INDEX idx_observations_description (observation_description(100))
) ENGINE=InnoDB;

-- ============================================================
-- PROCEDURES
-- ============================================================
CREATE TABLE IF NOT EXISTS procedures (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    encounter_id BIGINT,
    snomed_code VARCHAR(50),
    procedure_description VARCHAR(1000),
    procedure_date DATE,
    base_cost DECIMAL(12,2),
    reason_code VARCHAR(50),
    reason_description VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (encounter_id) REFERENCES encounters(id) ON DELETE SET NULL,
    INDEX idx_procedures_patient (patient_id),
    INDEX idx_procedures_date (procedure_date)
) ENGINE=InnoDB;

-- ============================================================
-- ALLERGIES
-- ============================================================
CREATE TABLE IF NOT EXISTS allergies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    encounter_id BIGINT,
    snomed_code VARCHAR(50),
    allergy_description VARCHAR(500),
    allergy_type VARCHAR(100),
    category VARCHAR(100),
    reaction_code VARCHAR(50),
    reaction_description VARCHAR(500),
    severity VARCHAR(50),
    start_date DATE,
    stop_date DATE,
    status VARCHAR(50) DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (encounter_id) REFERENCES encounters(id) ON DELETE SET NULL,
    INDEX idx_allergies_patient (patient_id),
    UNIQUE KEY uq_allergy (patient_id, snomed_code, start_date)
) ENGINE=InnoDB;

-- ============================================================
-- MEDICAL DOCUMENTS (uploaded PDFs)
-- ============================================================
CREATE TABLE IF NOT EXISTS medical_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    filename VARCHAR(500),
    original_filename VARCHAR(500),
    document_type VARCHAR(100),
    document_date DATE,
    extracted_text LONGTEXT,
    file_size BIGINT,
    mime_type VARCHAR(100),
    status VARCHAR(50) DEFAULT 'UPLOADED',
    error_message TEXT,
    upload_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_date TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    INDEX idx_docs_patient (patient_id),
    INDEX idx_docs_status (status)
) ENGINE=InnoDB;

-- ============================================================
-- EVIDENCE CHUNKS (for RAG / vector search)
-- ============================================================
CREATE TABLE IF NOT EXISTS evidence_chunks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    chunk_text TEXT NOT NULL,
    record_type VARCHAR(100),
    source_record_id BIGINT,
    source_document_id BIGINT,
    source_document_name VARCHAR(500),
    clinical_value VARCHAR(500),
    unit VARCHAR(100),
    record_date DATE,
    vector_id VARCHAR(255),
    relevance_score DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    INDEX idx_chunks_patient (patient_id),
    INDEX idx_chunks_record_type (record_type),
    INDEX idx_chunks_record_date (record_date)
) ENGINE=InnoDB;

-- ============================================================
-- QUESTION HISTORY
-- ============================================================
CREATE TABLE IF NOT EXISTS question_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    question TEXT NOT NULL,
    answer LONGTEXT,
    evidence_ids TEXT,
    has_conflict BOOLEAN DEFAULT FALSE,
    insufficient_evidence BOOLEAN DEFAULT FALSE,
    limitations TEXT,
    confidence_score DOUBLE,
    asked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    INDEX idx_qh_patient (patient_id),
    INDEX idx_qh_asked_at (asked_at)
) ENGINE=InnoDB;

-- ============================================================
-- IMPORT JOBS / LOGS
-- ============================================================
CREATE TABLE IF NOT EXISTS import_jobs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_name VARCHAR(200),
    status VARCHAR(50) DEFAULT 'PENDING',
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    total_rows INT DEFAULT 0,
    imported_rows INT DEFAULT 0,
    skipped_rows INT DEFAULT 0,
    failed_rows INT DEFAULT 0,
    error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================
-- CONTRADICTIONS
-- ============================================================
CREATE TABLE IF NOT EXISTS contradictions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    conflict_category VARCHAR(100),
    conflict_description TEXT,
    evidence_a_id BIGINT,
    evidence_a_type VARCHAR(100),
    evidence_a_text TEXT,
    evidence_a_date DATE,
    evidence_b_id BIGINT,
    evidence_b_type VARCHAR(100),
    evidence_b_text TEXT,
    evidence_b_date DATE,
    detection_method VARCHAR(100),
    status VARCHAR(50) DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    INDEX idx_contradictions_patient (patient_id)
) ENGINE=InnoDB;

-- ============================================================
-- EVALUATION RESULTS
-- ============================================================
CREATE TABLE IF NOT EXISTS evaluation_results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    test_run_id VARCHAR(100),
    test_name VARCHAR(200),
    patient_id BIGINT,
    question TEXT,
    expected_answer TEXT,
    actual_answer LONGTEXT,
    expected_evidence_ids TEXT,
    actual_evidence_ids TEXT,
    answer_correct BOOLEAN,
    citation_precision DOUBLE,
    citation_recall DOUBLE,
    retrieval_hit BOOLEAN,
    test_category VARCHAR(100),
    notes TEXT,
    evaluated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_eval_run (test_run_id)
) ENGINE=InnoDB;
