package com.mediassist.consultation;

import com.mediassist.doctor.DoctorProfile;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Audit trail entity tracking amendments and clinical corrections made to finalized medical records.
 */
@Entity
@Table(name = "medical_record_amendments")
public class MedicalRecordAmendment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medical_record_id", nullable = false)
    private MedicalRecord medicalRecord;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    @Column(name = "amendment_reason", nullable = false, length = 500)
    private String amendmentReason;

    @Column(name = "previous_diagnosis", nullable = false, length = 500)
    private String previousDiagnosis;

    @Column(name = "new_diagnosis", nullable = false, length = 500)
    private String newDiagnosis;

    @Column(name = "previous_treatment_plan", nullable = false, columnDefinition = "TEXT")
    private String previousTreatmentPlan;

    @Column(name = "new_treatment_plan", nullable = false, columnDefinition = "TEXT")
    private String newTreatmentPlan;

    @Column(name = "amendment_notes", nullable = true, columnDefinition = "TEXT")
    private String amendmentNotes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public MedicalRecordAmendment() {
    }

    public MedicalRecordAmendment(Long id, MedicalRecord medicalRecord, DoctorProfile doctor,
                                  String amendmentReason, String previousDiagnosis, String newDiagnosis,
                                  String previousTreatmentPlan, String newTreatmentPlan,
                                  String amendmentNotes, LocalDateTime createdAt) {
        this.id = id;
        this.medicalRecord = medicalRecord;
        this.doctor = doctor;
        this.amendmentReason = amendmentReason;
        this.previousDiagnosis = previousDiagnosis;
        this.newDiagnosis = newDiagnosis;
        this.previousTreatmentPlan = previousTreatmentPlan;
        this.newTreatmentPlan = newTreatmentPlan;
        this.amendmentNotes = amendmentNotes;
        this.createdAt = createdAt;
    }

    public static MedicalRecordAmendmentBuilder builder() {
        return new MedicalRecordAmendmentBuilder();
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MedicalRecord getMedicalRecord() {
        return medicalRecord;
    }

    public void setMedicalRecord(MedicalRecord medicalRecord) {
        this.medicalRecord = medicalRecord;
    }

    public DoctorProfile getDoctor() {
        return doctor;
    }

    public void setDoctor(DoctorProfile doctor) {
        this.doctor = doctor;
    }

    public String getAmendmentReason() {
        return amendmentReason;
    }

    public void setAmendmentReason(String amendmentReason) {
        this.amendmentReason = amendmentReason;
    }

    public String getPreviousDiagnosis() {
        return previousDiagnosis;
    }

    public void setPreviousDiagnosis(String previousDiagnosis) {
        this.previousDiagnosis = previousDiagnosis;
    }

    public String getNewDiagnosis() {
        return newDiagnosis;
    }

    public void setNewDiagnosis(String newDiagnosis) {
        this.newDiagnosis = newDiagnosis;
    }

    public String getPreviousTreatmentPlan() {
        return previousTreatmentPlan;
    }

    public void setPreviousTreatmentPlan(String previousTreatmentPlan) {
        this.previousTreatmentPlan = previousTreatmentPlan;
    }

    public String getNewTreatmentPlan() {
        return newTreatmentPlan;
    }

    public void setNewTreatmentPlan(String newTreatmentPlan) {
        this.newTreatmentPlan = newTreatmentPlan;
    }

    public String getAmendmentNotes() {
        return amendmentNotes;
    }

    public void setAmendmentNotes(String amendmentNotes) {
        this.amendmentNotes = amendmentNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public static class MedicalRecordAmendmentBuilder {
        private Long id;
        private MedicalRecord medicalRecord;
        private DoctorProfile doctor;
        private String amendmentReason;
        private String previousDiagnosis;
        private String newDiagnosis;
        private String previousTreatmentPlan;
        private String newTreatmentPlan;
        private String amendmentNotes;
        private LocalDateTime createdAt;

        public MedicalRecordAmendmentBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public MedicalRecordAmendmentBuilder medicalRecord(MedicalRecord medicalRecord) {
            this.medicalRecord = medicalRecord;
            return this;
        }

        public MedicalRecordAmendmentBuilder doctor(DoctorProfile doctor) {
            this.doctor = doctor;
            return this;
        }

        public MedicalRecordAmendmentBuilder amendmentReason(String amendmentReason) {
            this.amendmentReason = amendmentReason;
            return this;
        }

        public MedicalRecordAmendmentBuilder previousDiagnosis(String previousDiagnosis) {
            this.previousDiagnosis = previousDiagnosis;
            return this;
        }

        public MedicalRecordAmendmentBuilder newDiagnosis(String newDiagnosis) {
            this.newDiagnosis = newDiagnosis;
            return this;
        }

        public MedicalRecordAmendmentBuilder previousTreatmentPlan(String previousTreatmentPlan) {
            this.previousTreatmentPlan = previousTreatmentPlan;
            return this;
        }

        public MedicalRecordAmendmentBuilder newTreatmentPlan(String newTreatmentPlan) {
            this.newTreatmentPlan = newTreatmentPlan;
            return this;
        }

        public MedicalRecordAmendmentBuilder amendmentNotes(String amendmentNotes) {
            this.amendmentNotes = amendmentNotes;
            return this;
        }

        public MedicalRecordAmendmentBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public MedicalRecordAmendment build() {
            return new MedicalRecordAmendment(id, medicalRecord, doctor, amendmentReason,
                    previousDiagnosis, newDiagnosis, previousTreatmentPlan, newTreatmentPlan,
                    amendmentNotes, createdAt);
        }
    }
}

