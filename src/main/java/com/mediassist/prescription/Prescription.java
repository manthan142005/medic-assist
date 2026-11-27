package com.mediassist.prescription;

import com.mediassist.consultation.MedicalRecord;
import com.mediassist.doctor.DoctorProfile;
import com.mediassist.patient.PatientProfile;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing an authentic prescription authored and confirmed by a licensed doctor.
 */
@Entity
@Table(name = "prescriptions")
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private PatientProfile patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medical_record_id", nullable = false)
    private MedicalRecord medicalRecord;

    @Column(name = "prescription_date", nullable = false)
    private LocalDate prescriptionDate;

    @Column(name = "general_instructions", nullable = true, columnDefinition = "TEXT")
    private String generalInstructions;

    @Column(name = "validity_days", nullable = false)
    private Integer validityDays;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PrescriptionStatus status;

    @OneToMany(mappedBy = "prescription", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PrescriptionItem> items = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Prescription() {
    }

    public Prescription(Long id, PatientProfile patient, DoctorProfile doctor,
                        MedicalRecord medicalRecord, LocalDate prescriptionDate,
                        String generalInstructions, Integer validityDays,
                        PrescriptionStatus status, List<PrescriptionItem> items,
                        LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.medicalRecord = medicalRecord;
        this.prescriptionDate = prescriptionDate;
        this.generalInstructions = generalInstructions;
        this.validityDays = validityDays != null ? validityDays : 30;
        this.status = status != null ? status : PrescriptionStatus.ACTIVE;
        this.items = items != null ? items : new ArrayList<>();
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static PrescriptionBuilder builder() {
        return new PrescriptionBuilder();
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.prescriptionDate == null) {
            this.prescriptionDate = LocalDate.now();
        }
        if (this.validityDays == null) {
            this.validityDays = 30;
        }
        if (this.status == null) {
            this.status = PrescriptionStatus.ACTIVE;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void addItem(PrescriptionItem item) {
        items.add(item);
        item.setPrescription(this);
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

    public LocalDate getPrescriptionDate() {
        return prescriptionDate;
    }

    public void setPrescriptionDate(LocalDate prescriptionDate) {
        this.prescriptionDate = prescriptionDate;
    }

    public String getGeneralInstructions() {
        return generalInstructions;
    }

    public void setGeneralInstructions(String generalInstructions) {
        this.generalInstructions = generalInstructions;
    }

    public Integer getValidityDays() {
        return validityDays;
    }

    public void setValidityDays(Integer validityDays) {
        this.validityDays = validityDays;
    }

    public PrescriptionStatus getStatus() {
        return status;
    }

    public void setStatus(PrescriptionStatus status) {
        this.status = status;
    }

    public List<PrescriptionItem> getItems() {
        return items;
    }

    public void setItems(List<PrescriptionItem> items) {
        this.items = items;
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

    public static class PrescriptionBuilder {
        private Long id;
        private PatientProfile patient;
        private DoctorProfile doctor;
        private MedicalRecord medicalRecord;
        private LocalDate prescriptionDate;
        private String generalInstructions;
        private Integer validityDays = 30;
        private PrescriptionStatus status = PrescriptionStatus.ACTIVE;
        private List<PrescriptionItem> items = new ArrayList<>();
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public PrescriptionBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public PrescriptionBuilder patient(PatientProfile patient) {
            this.patient = patient;
            return this;
        }

        public PrescriptionBuilder doctor(DoctorProfile doctor) {
            this.doctor = doctor;
            return this;
        }

        public PrescriptionBuilder medicalRecord(MedicalRecord medicalRecord) {
            this.medicalRecord = medicalRecord;
            return this;
        }

        public PrescriptionBuilder prescriptionDate(LocalDate prescriptionDate) {
            this.prescriptionDate = prescriptionDate;
            return this;
        }

        public PrescriptionBuilder generalInstructions(String generalInstructions) {
            this.generalInstructions = generalInstructions;
            return this;
        }

        public PrescriptionBuilder validityDays(Integer validityDays) {
            this.validityDays = validityDays;
            return this;
        }

        public PrescriptionBuilder status(PrescriptionStatus status) {
            this.status = status;
            return this;
        }

        public PrescriptionBuilder items(List<PrescriptionItem> items) {
            this.items = items;
            return this;
        }

        public PrescriptionBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public PrescriptionBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Prescription build() {
            Prescription prescription = new Prescription(id, patient, doctor, medicalRecord,
                    prescriptionDate, generalInstructions, validityDays, status, items, createdAt, updatedAt);
            if (items != null) {
                items.forEach(item -> item.setPrescription(prescription));
            }
            return prescription;
        }
    }
}

