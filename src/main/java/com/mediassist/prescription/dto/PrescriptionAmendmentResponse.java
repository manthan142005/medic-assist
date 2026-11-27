package com.mediassist.prescription.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mediassist.prescription.PrescriptionAmendment;

import java.time.LocalDateTime;

/**
 * Read-only response DTO for a prescription amendment audit entry.
 */
public class PrescriptionAmendmentResponse {

    private Long id;
    private Long prescriptionId;
    private Long doctorId;
    private String doctorDisplayName;
    private String amendmentReason;
    private String changeSummary;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    public PrescriptionAmendmentResponse() {
    }

    public PrescriptionAmendmentResponse(Long id, Long prescriptionId, Long doctorId,
                                          String doctorDisplayName, String amendmentReason,
                                          String changeSummary, LocalDateTime createdAt) {
        this.id = id;
        this.prescriptionId = prescriptionId;
        this.doctorId = doctorId;
        this.doctorDisplayName = doctorDisplayName;
        this.amendmentReason = amendmentReason;
        this.changeSummary = changeSummary;
        this.createdAt = createdAt;
    }

    public static PrescriptionAmendmentResponse fromEntity(PrescriptionAmendment amendment) {
        return new PrescriptionAmendmentResponse(
                amendment.getId(),
                amendment.getPrescription().getId(),
                amendment.getDoctor().getId(),
                amendment.getDoctor().getDisplayName(),
                amendment.getAmendmentReason(),
                amendment.getChangeSummary(),
                amendment.getCreatedAt()
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(Long prescriptionId) { this.prescriptionId = prescriptionId; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public String getDoctorDisplayName() { return doctorDisplayName; }
    public void setDoctorDisplayName(String doctorDisplayName) { this.doctorDisplayName = doctorDisplayName; }

    public String getAmendmentReason() { return amendmentReason; }
    public void setAmendmentReason(String amendmentReason) { this.amendmentReason = amendmentReason; }

    public String getChangeSummary() { return changeSummary; }
    public void setChangeSummary(String changeSummary) { this.changeSummary = changeSummary; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
