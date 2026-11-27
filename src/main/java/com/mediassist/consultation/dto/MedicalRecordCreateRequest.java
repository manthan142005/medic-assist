package com.mediassist.consultation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Request payload for creating a patient medical record.
 * Authored exclusively by a verified medical practitioner.
 */
public class MedicalRecordCreateRequest {

    private Long appointmentId;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime consultationDateTime;

    @NotBlank(message = "Chief complaint is required")
    @Size(min = 2, max = 500, message = "Chief complaint must be between 2 and 500 characters")
    private String chiefComplaint;

    @NotBlank(message = "Symptoms are required")
    @Size(min = 2, max = 2000, message = "Symptoms must be between 2 and 2000 characters")
    private String symptoms;

    @Size(max = 2000, message = "Clinical observations cannot exceed 2000 characters")
    private String clinicalObservations;

    @NotBlank(message = "Diagnosis is required")
    @Size(min = 2, max = 500, message = "Diagnosis must be between 2 and 500 characters")
    private String diagnosis;

    @NotBlank(message = "Treatment plan is required")
    @Size(min = 2, max = 2000, message = "Treatment plan must be between 2 and 2000 characters")
    private String treatmentPlan;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;

    private Boolean isFinalized = false;

    public MedicalRecordCreateRequest() {
    }

    public MedicalRecordCreateRequest(Long appointmentId, LocalDateTime consultationDateTime,
                                      String chiefComplaint, String symptoms, String clinicalObservations,
                                      String diagnosis, String treatmentPlan, String notes,
                                      Boolean isFinalized) {
        this.appointmentId = appointmentId;
        this.consultationDateTime = consultationDateTime;
        this.chiefComplaint = chiefComplaint;
        this.symptoms = symptoms;
        this.clinicalObservations = clinicalObservations;
        this.diagnosis = diagnosis;
        this.treatmentPlan = treatmentPlan;
        this.notes = notes;
        this.isFinalized = isFinalized != null ? isFinalized : false;
    }

    public static MedicalRecordCreateRequestBuilder builder() {
        return new MedicalRecordCreateRequestBuilder();
    }

    public Long getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }

    public LocalDateTime getConsultationDateTime() {
        return consultationDateTime;
    }

    public void setConsultationDateTime(LocalDateTime consultationDateTime) {
        this.consultationDateTime = consultationDateTime;
    }

    public String getChiefComplaint() {
        return chiefComplaint;
    }

    public void setChiefComplaint(String chiefComplaint) {
        this.chiefComplaint = chiefComplaint;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getClinicalObservations() {
        return clinicalObservations;
    }

    public void setClinicalObservations(String clinicalObservations) {
        this.clinicalObservations = clinicalObservations;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getTreatmentPlan() {
        return treatmentPlan;
    }

    public void setTreatmentPlan(String treatmentPlan) {
        this.treatmentPlan = treatmentPlan;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Boolean getIsFinalized() {
        return isFinalized;
    }

    public void setIsFinalized(Boolean finalized) {
        isFinalized = finalized;
    }

    public static class MedicalRecordCreateRequestBuilder {
        private Long appointmentId;
        private LocalDateTime consultationDateTime;
        private String chiefComplaint;
        private String symptoms;
        private String clinicalObservations;
        private String diagnosis;
        private String treatmentPlan;
        private String notes;
        private Boolean isFinalized = false;

        public MedicalRecordCreateRequestBuilder appointmentId(Long appointmentId) {
            this.appointmentId = appointmentId;
            return this;
        }

        public MedicalRecordCreateRequestBuilder consultationDateTime(LocalDateTime consultationDateTime) {
            this.consultationDateTime = consultationDateTime;
            return this;
        }

        public MedicalRecordCreateRequestBuilder chiefComplaint(String chiefComplaint) {
            this.chiefComplaint = chiefComplaint;
            return this;
        }

        public MedicalRecordCreateRequestBuilder symptoms(String symptoms) {
            this.symptoms = symptoms;
            return this;
        }

        public MedicalRecordCreateRequestBuilder clinicalObservations(String clinicalObservations) {
            this.clinicalObservations = clinicalObservations;
            return this;
        }

        public MedicalRecordCreateRequestBuilder diagnosis(String diagnosis) {
            this.diagnosis = diagnosis;
            return this;
        }

        public MedicalRecordCreateRequestBuilder treatmentPlan(String treatmentPlan) {
            this.treatmentPlan = treatmentPlan;
            return this;
        }

        public MedicalRecordCreateRequestBuilder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public MedicalRecordCreateRequestBuilder isFinalized(Boolean isFinalized) {
            this.isFinalized = isFinalized;
            return this;
        }

        public MedicalRecordCreateRequest build() {
            return new MedicalRecordCreateRequest(appointmentId, consultationDateTime, chiefComplaint,
                    symptoms, clinicalObservations, diagnosis, treatmentPlan, notes, isFinalized);
        }
    }
}

