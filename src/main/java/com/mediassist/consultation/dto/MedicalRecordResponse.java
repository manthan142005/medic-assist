package com.mediassist.consultation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mediassist.consultation.MedicalRecord;

import java.time.LocalDateTime;

/**
 * Read-only response DTO carrying clinical medical record details.
 * Never exposes internal entity structure directly.
 */
public class MedicalRecordResponse {

    private Long id;
    private Long patientId;
    private String patientName;
    private String patientEmail;
    private Long doctorId;
    private String doctorDisplayName;
    private String doctorSpecialization;
    private Long appointmentId;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime consultationDateTime;

    private String chiefComplaint;
    private String symptoms;
    private String clinicalObservations;
    private String diagnosis;
    private String treatmentPlan;
    private String notes;
    private Boolean isFinalized;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;

    public MedicalRecordResponse() {
    }

    public MedicalRecordResponse(Long id, Long patientId, String patientName, String patientEmail,
                                  Long doctorId, String doctorDisplayName, String doctorSpecialization,
                                  Long appointmentId, LocalDateTime consultationDateTime,
                                  String chiefComplaint, String symptoms, String clinicalObservations,
                                  String diagnosis, String treatmentPlan, String notes,
                                  Boolean isFinalized, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.patientEmail = patientEmail;
        this.doctorId = doctorId;
        this.doctorDisplayName = doctorDisplayName;
        this.doctorSpecialization = doctorSpecialization;
        this.appointmentId = appointmentId;
        this.consultationDateTime = consultationDateTime;
        this.chiefComplaint = chiefComplaint;
        this.symptoms = symptoms;
        this.clinicalObservations = clinicalObservations;
        this.diagnosis = diagnosis;
        this.treatmentPlan = treatmentPlan;
        this.notes = notes;
        this.isFinalized = isFinalized;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Factory method mapping a fully-loaded MedicalRecord entity to this DTO.
     * Requires patient.user, doctor.user, and appointment to be loaded.
     */
    public static MedicalRecordResponse fromEntity(MedicalRecord record) {
        return new MedicalRecordResponse(
                record.getId(),
                record.getPatient().getId(),
                record.getPatient().getUser().getName(),
                record.getPatient().getUser().getEmail(),
                record.getDoctor().getId(),
                record.getDoctor().getDisplayName(),
                record.getDoctor().getSpecialization(),
                record.getAppointment() != null ? record.getAppointment().getId() : null,
                record.getConsultationDateTime(),
                record.getChiefComplaint(),
                record.getSymptoms(),
                record.getClinicalObservations(),
                record.getDiagnosis(),
                record.getTreatmentPlan(),
                record.getNotes(),
                record.getIsFinalized(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPatientEmail() { return patientEmail; }
    public void setPatientEmail(String patientEmail) { this.patientEmail = patientEmail; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public String getDoctorDisplayName() { return doctorDisplayName; }
    public void setDoctorDisplayName(String doctorDisplayName) { this.doctorDisplayName = doctorDisplayName; }

    public String getDoctorSpecialization() { return doctorSpecialization; }
    public void setDoctorSpecialization(String doctorSpecialization) { this.doctorSpecialization = doctorSpecialization; }

    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }

    public LocalDateTime getConsultationDateTime() { return consultationDateTime; }
    public void setConsultationDateTime(LocalDateTime consultationDateTime) { this.consultationDateTime = consultationDateTime; }

    public String getChiefComplaint() { return chiefComplaint; }
    public void setChiefComplaint(String chiefComplaint) { this.chiefComplaint = chiefComplaint; }

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public String getClinicalObservations() { return clinicalObservations; }
    public void setClinicalObservations(String clinicalObservations) { this.clinicalObservations = clinicalObservations; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getTreatmentPlan() { return treatmentPlan; }
    public void setTreatmentPlan(String treatmentPlan) { this.treatmentPlan = treatmentPlan; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Boolean getIsFinalized() { return isFinalized; }
    public void setIsFinalized(Boolean isFinalized) { this.isFinalized = isFinalized; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
