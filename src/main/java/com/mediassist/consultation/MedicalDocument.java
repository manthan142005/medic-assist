package com.mediassist.consultation;

import com.mediassist.doctor.DoctorProfile;
import com.mediassist.patient.PatientProfile;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Entity representing metadata for uploaded medical documents and reports.
 */
@Entity
@Table(name = "medical_documents")
public class MedicalDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private PatientProfile patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "doctor_id", nullable = true)
    private DoctorProfile doctor;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "medical_record_id", nullable = true)
    private MedicalRecord medicalRecord;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private DocumentCategory category;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "stored_file_name", nullable = false, length = 255)
    private String storedFileName;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "storage_path", nullable = false, length = 500)
    private String storagePath;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public MedicalDocument() {
    }

    public MedicalDocument(Long id, PatientProfile patient, DoctorProfile doctor,
                           MedicalRecord medicalRecord, String title, DocumentCategory category,
                           String fileName, String storedFileName, String contentType,
                           Long fileSize, String storagePath, LocalDateTime createdAt,
                           LocalDateTime updatedAt) {
        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.medicalRecord = medicalRecord;
        this.title = title;
        this.category = category;
        this.fileName = fileName;
        this.storedFileName = storedFileName;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.storagePath = storagePath;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static MedicalDocumentBuilder builder() {
        return new MedicalDocumentBuilder();
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PatientProfile getPatient() {
        return patient;
    }

    public void setPatient(PatientProfile patient) {
        this.patient = patient;
    }

    public DoctorProfile getDoctor() {
        return doctor;
    }

    public void setDoctor(DoctorProfile doctor) {
        this.doctor = doctor;
    }

    public MedicalRecord getMedicalRecord() {
        return medicalRecord;
    }

    public void setMedicalRecord(MedicalRecord medicalRecord) {
        this.medicalRecord = medicalRecord;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public DocumentCategory getCategory() {
        return category;
    }

    public void setCategory(DocumentCategory category) {
        this.category = category;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getStoredFileName() {
        return storedFileName;
    }

    public void setStoredFileName(String storedFileName) {
        this.storedFileName = storedFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static class MedicalDocumentBuilder {
        private Long id;
        private PatientProfile patient;
        private DoctorProfile doctor;
        private MedicalRecord medicalRecord;
        private String title;
        private DocumentCategory category;
        private String fileName;
        private String storedFileName;
        private String contentType;
        private Long fileSize;
        private String storagePath;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public MedicalDocumentBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public MedicalDocumentBuilder patient(PatientProfile patient) {
            this.patient = patient;
            return this;
        }

        public MedicalDocumentBuilder doctor(DoctorProfile doctor) {
            this.doctor = doctor;
            return this;
        }

        public MedicalDocumentBuilder medicalRecord(MedicalRecord medicalRecord) {
            this.medicalRecord = medicalRecord;
            return this;
        }

        public MedicalDocumentBuilder title(String title) {
            this.title = title;
            return this;
        }

        public MedicalDocumentBuilder category(DocumentCategory category) {
            this.category = category;
            return this;
        }

        public MedicalDocumentBuilder fileName(String fileName) {
            this.fileName = fileName;
            return this;
        }

        public MedicalDocumentBuilder storedFileName(String storedFileName) {
            this.storedFileName = storedFileName;
            return this;
        }

        public MedicalDocumentBuilder contentType(String contentType) {
            this.contentType = contentType;
            return this;
        }

        public MedicalDocumentBuilder fileSize(Long fileSize) {
            this.fileSize = fileSize;
            return this;
        }

        public MedicalDocumentBuilder storagePath(String storagePath) {
            this.storagePath = storagePath;
            return this;
        }

        public MedicalDocumentBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public MedicalDocumentBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public MedicalDocument build() {
            return new MedicalDocument(id, patient, doctor, medicalRecord, title, category,
                    fileName, storedFileName, contentType, fileSize, storagePath, createdAt, updatedAt);
        }
    }
}

