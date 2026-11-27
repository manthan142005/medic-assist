package com.mediassist.prescription;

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
 * Audit trail entity tracking amendments and clinical corrections made to issued prescriptions.
 */
@Entity
@Table(name = "prescription_amendments")
public class PrescriptionAmendment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prescription_id", nullable = false)
    private Prescription prescription;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    @Column(name = "amendment_reason", nullable = false, length = 500)
    private String amendmentReason;

    @Column(name = "change_summary", nullable = false, columnDefinition = "TEXT")
    private String changeSummary;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public PrescriptionAmendment() {
    }

    public PrescriptionAmendment(Long id, Prescription prescription, DoctorProfile doctor,
                                 String amendmentReason, String changeSummary, LocalDateTime createdAt) {
        this.id = id;
        this.prescription = prescription;
        this.doctor = doctor;
        this.amendmentReason = amendmentReason;
        this.changeSummary = changeSummary;
        this.createdAt = createdAt;
    }

    public static PrescriptionAmendmentBuilder builder() {
        return new PrescriptionAmendmentBuilder();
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

    public Prescription getPrescription() {
        return prescription;
    }

    public void setPrescription(Prescription prescription) {
        this.prescription = prescription;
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

    public String getChangeSummary() {
        return changeSummary;
    }

    public void setChangeSummary(String changeSummary) {
        this.changeSummary = changeSummary;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public static class PrescriptionAmendmentBuilder {
        private Long id;
        private Prescription prescription;
        private DoctorProfile doctor;
        private String amendmentReason;
        private String changeSummary;
        private LocalDateTime createdAt;

        public PrescriptionAmendmentBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public PrescriptionAmendmentBuilder prescription(Prescription prescription) {
            this.prescription = prescription;
            return this;
        }

        public PrescriptionAmendmentBuilder doctor(DoctorProfile doctor) {
            this.doctor = doctor;
            return this;
        }

        public PrescriptionAmendmentBuilder amendmentReason(String amendmentReason) {
            this.amendmentReason = amendmentReason;
            return this;
        }

        public PrescriptionAmendmentBuilder changeSummary(String changeSummary) {
            this.changeSummary = changeSummary;
            return this;
        }

        public PrescriptionAmendmentBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public PrescriptionAmendment build() {
            return new PrescriptionAmendment(id, prescription, doctor, amendmentReason, changeSummary, createdAt);
        }
    }
}

