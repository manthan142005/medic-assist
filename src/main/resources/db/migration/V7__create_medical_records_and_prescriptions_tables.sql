-- Flyway Migration: V7__create_medical_records_and_prescriptions_tables.sql
-- Module: Medical Records and Prescriptions Management

CREATE TABLE medical_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    appointment_id BIGINT NULL,
    consultation_date_time DATETIME(6) NOT NULL,
    chief_complaint VARCHAR(500) NOT NULL,
    symptoms TEXT NOT NULL,
    clinical_observations TEXT NULL,
    diagnosis VARCHAR(500) NOT NULL,
    treatment_plan TEXT NOT NULL,
    notes TEXT NULL,
    is_finalized BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_medical_records_patient FOREIGN KEY (patient_id) REFERENCES patient_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_medical_records_doctor FOREIGN KEY (doctor_id) REFERENCES doctor_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_medical_records_appointment FOREIGN KEY (appointment_id) REFERENCES appointments (id) ON DELETE SET NULL
);

CREATE INDEX idx_medical_records_patient ON medical_records (patient_id);
CREATE INDEX idx_medical_records_doctor ON medical_records (doctor_id);
CREATE INDEX idx_medical_records_appointment ON medical_records (appointment_id);
CREATE INDEX idx_medical_records_date ON medical_records (consultation_date_time);

CREATE TABLE medical_record_amendments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    medical_record_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    amendment_reason VARCHAR(500) NOT NULL,
    previous_diagnosis VARCHAR(500) NOT NULL,
    new_diagnosis VARCHAR(500) NOT NULL,
    previous_treatment_plan TEXT NOT NULL,
    new_treatment_plan TEXT NOT NULL,
    amendment_notes TEXT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_mr_amendments_record FOREIGN KEY (medical_record_id) REFERENCES medical_records (id) ON DELETE CASCADE,
    CONSTRAINT fk_mr_amendments_doctor FOREIGN KEY (doctor_id) REFERENCES doctor_profiles (id) ON DELETE CASCADE
);

CREATE INDEX idx_mr_amendments_record ON medical_record_amendments (medical_record_id);

CREATE TABLE prescriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    medical_record_id BIGINT NOT NULL,
    prescription_date DATE NOT NULL,
    general_instructions TEXT NULL,
    validity_days INT NOT NULL DEFAULT 30,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_prescriptions_patient FOREIGN KEY (patient_id) REFERENCES patient_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_prescriptions_doctor FOREIGN KEY (doctor_id) REFERENCES doctor_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_prescriptions_record FOREIGN KEY (medical_record_id) REFERENCES medical_records (id) ON DELETE CASCADE
);

CREATE INDEX idx_prescriptions_patient ON prescriptions (patient_id);
CREATE INDEX idx_prescriptions_doctor ON prescriptions (doctor_id);
CREATE INDEX idx_prescriptions_record ON prescriptions (medical_record_id);

CREATE TABLE prescription_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    prescription_id BIGINT NOT NULL,
    medicine_name VARCHAR(200) NOT NULL,
    dosage VARCHAR(100) NOT NULL,
    frequency VARCHAR(100) NOT NULL,
    duration VARCHAR(100) NOT NULL,
    route VARCHAR(50) NULL,
    instructions VARCHAR(500) NULL,
    quantity INT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_prescription_items_prescription FOREIGN KEY (prescription_id) REFERENCES prescriptions (id) ON DELETE CASCADE
);

CREATE INDEX idx_prescription_items_prescription ON prescription_items (prescription_id);

CREATE TABLE prescription_amendments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    prescription_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    amendment_reason VARCHAR(500) NOT NULL,
    change_summary TEXT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_rx_amendments_prescription FOREIGN KEY (prescription_id) REFERENCES prescriptions (id) ON DELETE CASCADE,
    CONSTRAINT fk_rx_amendments_doctor FOREIGN KEY (doctor_id) REFERENCES doctor_profiles (id) ON DELETE CASCADE
);

CREATE INDEX idx_rx_amendments_prescription ON prescription_amendments (prescription_id);

CREATE TABLE medical_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NULL,
    medical_record_id BIGINT NULL,
    title VARCHAR(200) NOT NULL,
    category VARCHAR(50) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    storage_path VARCHAR(500) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_documents_patient FOREIGN KEY (patient_id) REFERENCES patient_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_documents_doctor FOREIGN KEY (doctor_id) REFERENCES doctor_profiles (id) ON DELETE SET NULL,
    CONSTRAINT fk_documents_record FOREIGN KEY (medical_record_id) REFERENCES medical_records (id) ON DELETE SET NULL
);

CREATE INDEX idx_documents_patient ON medical_documents (patient_id);
CREATE INDEX idx_documents_record ON medical_documents (medical_record_id);

