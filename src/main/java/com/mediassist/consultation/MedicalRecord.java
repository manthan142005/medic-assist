package com.mediassist.consultation;

import com.mediassist.appointment.Appointment;
import com.mediassist.doctor.DoctorProfile;
import com.mediassist.patient.PatientProfile;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
 * Entity representing an authentic doctor-authored clinical medical record / consultation.
 */
@Entity
@Table(name = "medical_records")
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private PatientProfile patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "appointment_id", nullable = true)
    private Appointment appointment;

    @Column(name = "consultation_date_time", nullable = false)
    private LocalDateTime consultationDateTime;

    @Column(name = "chief_complaint", nullable = false, length = 500)
    private String chiefComplaint;

    @Column(name = "symptoms", nullable = false, columnDefinition = "TEXT")
    private String symptoms;

    @Column(name = "clinical_observations", nullable = true, columnDefinition = "TEXT")
    private String clinicalObservations;

    @Column(name = "diagnosis", nullable = false, length = 500)
    private String diagnosis;

    @Column(name = "treatment_plan", nullable = false, columnDefinition = "TEXT")
    private String treatmentPlan;

    @Column(name = "notes", nullable = true, columnDefinition = "TEXT")
    private String notes;

    @Column(name = "is_finalized", nullable = false)
    private Boolean isFinalized;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public MedicalRecord() {
    }

    public MedicalRecord(Long id, PatientProfile patient, DoctorProfile doctor,
                         Appointment appointment, LocalDateTime consultationDateTime,
                         String chiefComplaint, String symptoms, String clinicalObservations,
                         String diagnosis, String treatmentPlan, String notes,
                         Boolean isFinalized, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.appointment = appointment;
        this.consultationDateTime = consultationDateTime;
        this.chiefComplaint = chiefComplaint;
        this.symptoms = symptoms;
        this.clinicalObservations = clinicalObservations;
        this.diagnosis = diagnosis;
        this.treatmentPlan = treatmentPlan;
        this.notes = notes;
        this.isFinalized = isFinalized != null ? isFinalized : false;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static MedicalRecordBuilder builder() {
        return new MedicalRecordBuilder();
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.consultationDateTime == null) {
            this.consultationDateTime = now;
        }
        if (this.isFinalized == null) {
            this.isFinalized = false;
        }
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

    public Appointment getAppointment() {
        return appointment;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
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

    public static class MedicalRecordBuilder {
        private Long id;
        private PatientProfile patient;
        private DoctorProfile doctor;
        private Appointment appointment;
        private LocalDateTime consultationDateTime;
        private String chiefComplaint;
        private String symptoms;
        private String clinicalObservations;
        private String diagnosis;
        private String treatmentPlan;
        private String notes;
        private Boolean isFinalized = false;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public MedicalRecordBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public MedicalRecordBuilder patient(PatientProfile patient) {
            this.patient = patient;
            return this;
        }

        public MedicalRecordBuilder doctor(DoctorProfile doctor) {
            this.doctor = doctor;
            return this;
        }

        public MedicalRecordBuilder appointment(Appointment appointment) {
            this.appointment = appointment;
            return this;
        }

        public MedicalRecordBuilder consultationDateTime(LocalDateTime consultationDateTime) {
            this.consultationDateTime = consultationDateTime;
            return this;
        }

        public MedicalRecordBuilder chiefComplaint(String chiefComplaint) {
            this.chiefComplaint = chiefComplaint;
            return this;
        }

        public MedicalRecordBuilder symptoms(String symptoms) {
            this.symptoms = symptoms;
            return this;
        }

        public MedicalRecordBuilder clinicalObservations(String clinicalObservations) {
            this.clinicalObservations = clinicalObservations;
            return this;
        }

        public MedicalRecordBuilder diagnosis(String diagnosis) {
            this.diagnosis = diagnosis;
            return this;
        }

        public MedicalRecordBuilder treatmentPlan(String treatmentPlan) {
            this.treatmentPlan = treatmentPlan;
            return this;
        }

        public MedicalRecordBuilder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public MedicalRecordBuilder isFinalized(Boolean isFinalized) {
            this.isFinalized = isFinalized;
            return this;
        }

        public MedicalRecordBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public MedicalRecordBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public MedicalRecord build() {
            return new MedicalRecord(id, patient, doctor, appointment, consultationDateTime,
                    chiefComplaint, symptoms, clinicalObservations, diagnosis, treatmentPlan,
                    notes, isFinalized, createdAt, updatedAt);
        }
    }
}

