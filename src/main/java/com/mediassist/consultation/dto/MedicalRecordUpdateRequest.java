package com.mediassist.consultation.dto;

import jakarta.validation.constraints.Size;

/**
 * Request payload for updating or amending an existing medical record.
 */
public class MedicalRecordUpdateRequest {

    @Size(min = 2, max = 500, message = "Chief complaint must be between 2 and 500 characters")
    private String chiefComplaint;

    @Size(min = 2, max = 2000, message = "Symptoms must be between 2 and 2000 characters")
    private String symptoms;

    @Size(max = 2000, message = "Clinical observations cannot exceed 2000 characters")
    private String clinicalObservations;

    @Size(min = 2, max = 500, message = "Diagnosis must be between 2 and 500 characters")
    private String diagnosis;

    @Size(min = 2, max = 2000, message = "Treatment plan must be between 2 and 2000 characters")
    private String treatmentPlan;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;

    private Boolean isFinalized;

    @Size(max = 500, message = "Amendment reason cannot exceed 500 characters")
    private String amendmentReason;

    public MedicalRecordUpdateRequest() {
    }

    public MedicalRecordUpdateRequest(String chiefComplaint, String symptoms, String clinicalObservations,
                                      String diagnosis, String treatmentPlan, String notes,
                                      Boolean isFinalized, String amendmentReason) {
        this.chiefComplaint = chiefComplaint;
        this.symptoms = symptoms;
        this.clinicalObservations = clinicalObservations;
        this.diagnosis = diagnosis;
        this.treatmentPlan = treatmentPlan;
        this.notes = notes;
        this.isFinalized = isFinalized;
        this.amendmentReason = amendmentReason;
    }

    public static MedicalRecordUpdateRequestBuilder builder() {
        return new MedicalRecordUpdateRequestBuilder();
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

    public String getAmendmentReason() {
        return amendmentReason;
    }

    public void setAmendmentReason(String amendmentReason) {
        this.amendmentReason = amendmentReason;
    }

    public static class MedicalRecordUpdateRequestBuilder {
        private String chiefComplaint;
        private String symptoms;
        private String clinicalObservations;
        private String diagnosis;
        private String treatmentPlan;
        private String notes;
        private Boolean isFinalized;
        private String amendmentReason;

        public MedicalRecordUpdateRequestBuilder chiefComplaint(String chiefComplaint) {
            this.chiefComplaint = chiefComplaint;
            return this;
        }

        public MedicalRecordUpdateRequestBuilder symptoms(String symptoms) {
            this.symptoms = symptoms;
            return this;
        }

        public MedicalRecordUpdateRequestBuilder clinicalObservations(String clinicalObservations) {
            this.clinicalObservations = clinicalObservations;
            return this;
        }

        public MedicalRecordUpdateRequestBuilder diagnosis(String diagnosis) {
            this.diagnosis = diagnosis;
            return this;
        }

        public MedicalRecordUpdateRequestBuilder treatmentPlan(String treatmentPlan) {
            this.treatmentPlan = treatmentPlan;
            return this;
        }

        public MedicalRecordUpdateRequestBuilder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public MedicalRecordUpdateRequestBuilder isFinalized(Boolean isFinalized) {
            this.isFinalized = isFinalized;
            return this;
        }

        public MedicalRecordUpdateRequestBuilder amendmentReason(String amendmentReason) {
            this.amendmentReason = amendmentReason;
            return this;
        }

        public MedicalRecordUpdateRequest build() {
            return new MedicalRecordUpdateRequest(chiefComplaint, symptoms, clinicalObservations,
                    diagnosis, treatmentPlan, notes, isFinalized, amendmentReason);
        }
    }
}

