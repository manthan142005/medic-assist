package com.mediassist.consultation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mediassist.consultation.DocumentCategory;
import com.mediassist.consultation.MedicalDocument;

import java.time.LocalDateTime;

/**
 * Read-only response DTO for medical document metadata.
 * Never exposes storedFileName or storagePath to clients.
 */
public class MedicalDocumentResponse {

    private Long id;
    private Long patientId;
    private Long doctorId;
    private Long medicalRecordId;
    private String title;
    private DocumentCategory category;
    private String fileName;
    private String contentType;
    private Long fileSize;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    public MedicalDocumentResponse() {
    }

    public MedicalDocumentResponse(Long id, Long patientId, Long doctorId, Long medicalRecordId,
                                    String title, DocumentCategory category, String fileName,
                                    String contentType, Long fileSize, LocalDateTime createdAt) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.medicalRecordId = medicalRecordId;
        this.title = title;
        this.category = category;
        this.fileName = fileName;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.createdAt = createdAt;
    }

    public static MedicalDocumentResponse fromEntity(MedicalDocument doc) {
        return new MedicalDocumentResponse(
                doc.getId(),
                doc.getPatient().getId(),
                doc.getDoctor() != null ? doc.getDoctor().getId() : null,
                doc.getMedicalRecord() != null ? doc.getMedicalRecord().getId() : null,
                doc.getTitle(),
                doc.getCategory(),
                doc.getFileName(),
                doc.getContentType(),
                doc.getFileSize(),
                doc.getCreatedAt()
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public Long getMedicalRecordId() { return medicalRecordId; }
    public void setMedicalRecordId(Long medicalRecordId) { this.medicalRecordId = medicalRecordId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public DocumentCategory getCategory() { return category; }
    public void setCategory(DocumentCategory category) { this.category = category; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
