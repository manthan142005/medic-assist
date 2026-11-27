package com.mediassist.consultation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mediassist.consultation.MedicalRecordAmendment;

import java.time.LocalDateTime;

/**
 * Read-only response DTO for a medical record amendment audit entry.
 */
public class MedicalRecordAmendmentResponse {

    private Long id;
    private Long medicalRecordId;
    private Long doctorId;
    private String doctorDisplayName;
    private String amendmentReason;
    private String previousDiagnosis;
    private String newDiagnosis;
    private String previousTreatmentPlan;
    private String newTreatmentPlan;
    private String amendmentNotes;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    public MedicalRecordAmendmentResponse() {
    }

    public MedicalRecordAmendmentResponse(Long id, Long medicalRecordId, Long doctorId,
                                           String doctorDisplayName, String amendmentReason,
                                           String previousDiagnosis, String newDiagnosis,
                                           String previousTreatmentPlan, String newTreatmentPlan,
                                           String amendmentNotes, LocalDateTime createdAt) {
        this.id = id;
        this.medicalRecordId = medicalRecordId;
        this.doctorId = doctorId;
        this.doctorDisplayName = doctorDisplayName;
        this.amendmentReason = amendmentReason;
        this.previousDiagnosis = previousDiagnosis;
        this.newDiagnosis = newDiagnosis;
        this.previousTreatmentPlan = previousTreatmentPlan;
        this.newTreatmentPlan = newTreatmentPlan;
        this.amendmentNotes = amendmentNotes;
        this.createdAt = createdAt;
    }

    public static MedicalRecordAmendmentResponse fromEntity(MedicalRecordAmendment amendment) {
        return new MedicalRecordAmendmentResponse(
                amendment.getId(),
                amendment.getMedicalRecord().getId(),
                amendment.getDoctor().getId(),
                amendment.getDoctor().getDisplayName(),
                amendment.getAmendmentReason(),
                amendment.getPreviousDiagnosis(),
                amendment.getNewDiagnosis(),
                amendment.getPreviousTreatmentPlan(),
                amendment.getNewTreatmentPlan(),
                amendment.getAmendmentNotes(),
                amendment.getCreatedAt()
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMedicalRecordId() { return medicalRecordId; }
    public void setMedicalRecordId(Long medicalRecordId) { this.medicalRecordId = medicalRecordId; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public String getDoctorDisplayName() { return doctorDisplayName; }
    public void setDoctorDisplayName(String doctorDisplayName) { this.doctorDisplayName = doctorDisplayName; }

    public String getAmendmentReason() { return amendmentReason; }
    public void setAmendmentReason(String amendmentReason) { this.amendmentReason = amendmentReason; }

    public String getPreviousDiagnosis() { return previousDiagnosis; }
    public void setPreviousDiagnosis(String previousDiagnosis) { this.previousDiagnosis = previousDiagnosis; }

    public String getNewDiagnosis() { return newDiagnosis; }
    public void setNewDiagnosis(String newDiagnosis) { this.newDiagnosis = newDiagnosis; }

    public String getPreviousTreatmentPlan() { return previousTreatmentPlan; }
    public void setPreviousTreatmentPlan(String previousTreatmentPlan) { this.previousTreatmentPlan = previousTreatmentPlan; }

    public String getNewTreatmentPlan() { return newTreatmentPlan; }
    public void setNewTreatmentPlan(String newTreatmentPlan) { this.newTreatmentPlan = newTreatmentPlan; }

    public String getAmendmentNotes() { return amendmentNotes; }
    public void setAmendmentNotes(String amendmentNotes) { this.amendmentNotes = amendmentNotes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
