package com.mediassist.prescription.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mediassist.prescription.Prescription;
import com.mediassist.prescription.PrescriptionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Read-only response DTO carrying full prescription details including all items.
 */
public class PrescriptionResponse {

    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorDisplayName;
    private Long medicalRecordId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate prescriptionDate;

    private String generalInstructions;
    private Integer validityDays;
    private PrescriptionStatus status;
    private List<PrescriptionItemResponse> items;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;

    public PrescriptionResponse() {
    }

    public PrescriptionResponse(Long id, Long patientId, String patientName,
                                 Long doctorId, String doctorDisplayName, Long medicalRecordId,
                                 LocalDate prescriptionDate, String generalInstructions,
                                 Integer validityDays, PrescriptionStatus status,
                                 List<PrescriptionItemResponse> items,
                                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorId = doctorId;
        this.doctorDisplayName = doctorDisplayName;
        this.medicalRecordId = medicalRecordId;
        this.prescriptionDate = prescriptionDate;
        this.generalInstructions = generalInstructions;
        this.validityDays = validityDays;
        this.status = status;
        this.items = items;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static PrescriptionResponse fromEntity(Prescription prescription) {
        List<PrescriptionItemResponse> itemResponses = prescription.getItems() == null
                ? List.of()
                : prescription.getItems().stream()
                        .map(PrescriptionItemResponse::fromEntity)
                        .collect(Collectors.toList());
        return new PrescriptionResponse(
                prescription.getId(),
                prescription.getPatient().getId(),
                prescription.getPatient().getUser().getName(),
                prescription.getDoctor().getId(),
                prescription.getDoctor().getDisplayName(),
                prescription.getMedicalRecord().getId(),
                prescription.getPrescriptionDate(),
                prescription.getGeneralInstructions(),
                prescription.getValidityDays(),
                prescription.getStatus(),
                itemResponses,
                prescription.getCreatedAt(),
                prescription.getUpdatedAt()
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public String getDoctorDisplayName() { return doctorDisplayName; }
    public void setDoctorDisplayName(String doctorDisplayName) { this.doctorDisplayName = doctorDisplayName; }

    public Long getMedicalRecordId() { return medicalRecordId; }
    public void setMedicalRecordId(Long medicalRecordId) { this.medicalRecordId = medicalRecordId; }

    public LocalDate getPrescriptionDate() { return prescriptionDate; }
    public void setPrescriptionDate(LocalDate prescriptionDate) { this.prescriptionDate = prescriptionDate; }

    public String getGeneralInstructions() { return generalInstructions; }
    public void setGeneralInstructions(String generalInstructions) { this.generalInstructions = generalInstructions; }

    public Integer getValidityDays() { return validityDays; }
    public void setValidityDays(Integer validityDays) { this.validityDays = validityDays; }

    public PrescriptionStatus getStatus() { return status; }
    public void setStatus(PrescriptionStatus status) { this.status = status; }

    public List<PrescriptionItemResponse> getItems() { return items; }
    public void setItems(List<PrescriptionItemResponse> items) { this.items = items; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
