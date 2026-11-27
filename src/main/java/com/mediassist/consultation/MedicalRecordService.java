package com.mediassist.consultation;

import com.mediassist.appointment.Appointment;
import com.mediassist.appointment.AppointmentRepository;
import com.mediassist.consultation.dto.MedicalRecordAmendmentResponse;
import com.mediassist.consultation.dto.MedicalRecordCreateRequest;
import com.mediassist.consultation.dto.MedicalRecordResponse;
import com.mediassist.consultation.dto.MedicalRecordUpdateRequest;
import com.mediassist.doctor.DoctorProfile;
import com.mediassist.doctor.DoctorProfileRepository;
import com.mediassist.exception.InvalidMedicalRecordException;
import com.mediassist.exception.MedicalRecordNotFoundException;
import com.mediassist.exception.ProfileNotFoundException;
import com.mediassist.patient.PatientProfile;
import com.mediassist.patient.PatientProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing clinical medical record creation, retrieval, and amendment.
 * Enforces strict doctor-patient authorization using shared appointment history.
 * Prescriptions are exclusively doctor-authored — no AI or automated diagnosis.
 */
@Service
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final MedicalRecordAmendmentRepository amendmentRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final AppointmentRepository appointmentRepository;

    @Autowired
    public MedicalRecordService(MedicalRecordRepository medicalRecordRepository,
                                 MedicalRecordAmendmentRepository amendmentRepository,
                                 DoctorProfileRepository doctorProfileRepository,
                                 PatientProfileRepository patientProfileRepository,
                                 AppointmentRepository appointmentRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.amendmentRepository = amendmentRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.appointmentRepository = appointmentRepository;
    }

    /**
     * Creates a clinical medical record for a patient.
     * The creating doctor must have at least one shared appointment with the patient.
     * Doctor identity is derived from JWT — never from request body.
     */
    @Transactional
    public MedicalRecordResponse createMedicalRecord(String doctorEmail, Long patientId,
                                                      MedicalRecordCreateRequest request) {
        DoctorProfile doctor = getDoctorByEmail(doctorEmail);
        PatientProfile patient = getPatientById(patientId);

        if (!appointmentRepository.existsByDoctorIdAndPatientId(doctor.getId(), patient.getId())) {
            throw new AccessDeniedException(
                    "Doctor is not authorized to create records for patient ID: " + patientId);
        }

        Appointment appointment = null;
        if (request.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(request.getAppointmentId()).orElse(null);
        }

        MedicalRecord record = MedicalRecord.builder()
                .patient(patient)
                .doctor(doctor)
                .appointment(appointment)
                .consultationDateTime(request.getConsultationDateTime())
                .chiefComplaint(request.getChiefComplaint().trim())
                .symptoms(request.getSymptoms().trim())
                .clinicalObservations(request.getClinicalObservations() != null
                        ? request.getClinicalObservations().trim() : null)
                .diagnosis(request.getDiagnosis().trim())
                .treatmentPlan(request.getTreatmentPlan().trim())
                .notes(request.getNotes() != null ? request.getNotes().trim() : null)
                .isFinalized(request.getIsFinalized() != null ? request.getIsFinalized() : false)
                .build();

        MedicalRecord saved = medicalRecordRepository.save(record);
        // Reload with JOIN FETCH to populate lazy associations for DTO mapping
        MedicalRecord loaded = medicalRecordRepository.findByIdWithDetails(saved.getId()).orElse(saved);
        return MedicalRecordResponse.fromEntity(loaded);
    }

    /**
     * Retrieves all records this doctor has created for a specific patient.
     */
    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> getPatientRecordsForDoctor(String doctorEmail, Long patientId) {
        DoctorProfile doctor = getDoctorByEmail(doctorEmail);
        // Verify patient exists
        getPatientById(patientId);
        return medicalRecordRepository
                .findAllByDoctorIdAndPatientIdWithDetails(doctor.getId(), patientId)
                .stream()
                .map(MedicalRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a single record by ID, verifying the requesting doctor authored it.
     */
    @Transactional(readOnly = true)
    public MedicalRecordResponse getRecordForDoctor(String doctorEmail, Long recordId) {
        DoctorProfile doctor = getDoctorByEmail(doctorEmail);
        MedicalRecord record = loadRecordWithDetails(recordId);
        if (!record.getDoctor().getId().equals(doctor.getId())) {
            throw new AccessDeniedException("Access denied to medical record ID: " + recordId);
        }
        return MedicalRecordResponse.fromEntity(record);
    }

    /**
     * Updates a medical record.
     * If NOT finalized: applies changes directly (no amendment entry).
     * If IS finalized: requires amendmentReason; saves audit entry before applying changes.
     */
    @Transactional
    public MedicalRecordResponse updateRecord(String doctorEmail, Long recordId,
                                               MedicalRecordUpdateRequest request) {
        DoctorProfile doctor = getDoctorByEmail(doctorEmail);
        MedicalRecord record = loadRecordWithDetails(recordId);

        if (!record.getDoctor().getId().equals(doctor.getId())) {
            throw new AccessDeniedException("Access denied to medical record ID: " + recordId);
        }

        boolean isFinalized = Boolean.TRUE.equals(record.getIsFinalized());

        if (isFinalized) {
            if (request.getAmendmentReason() == null || request.getAmendmentReason().isBlank()) {
                throw new InvalidMedicalRecordException(
                        "Amendment reason is required when updating a finalized medical record");
            }
            String newDiagnosis = request.getDiagnosis() != null
                    ? request.getDiagnosis().trim() : record.getDiagnosis();
            String newTreatmentPlan = request.getTreatmentPlan() != null
                    ? request.getTreatmentPlan().trim() : record.getTreatmentPlan();

            MedicalRecordAmendment amendment = MedicalRecordAmendment.builder()
                    .medicalRecord(record)
                    .doctor(doctor)
                    .amendmentReason(request.getAmendmentReason().trim())
                    .previousDiagnosis(record.getDiagnosis())
                    .newDiagnosis(newDiagnosis)
                    .previousTreatmentPlan(record.getTreatmentPlan())
                    .newTreatmentPlan(newTreatmentPlan)
                    .amendmentNotes(request.getNotes() != null ? request.getNotes().trim() : null)
                    .build();
            amendmentRepository.save(amendment);
        }

        // Apply mutable field updates — only update fields explicitly provided
        if (request.getChiefComplaint() != null) {
            record.setChiefComplaint(request.getChiefComplaint().trim());
        }
        if (request.getSymptoms() != null) {
            record.setSymptoms(request.getSymptoms().trim());
        }
        if (request.getClinicalObservations() != null) {
            record.setClinicalObservations(request.getClinicalObservations().trim());
        }
        if (request.getDiagnosis() != null) {
            record.setDiagnosis(request.getDiagnosis().trim());
        }
        if (request.getTreatmentPlan() != null) {
            record.setTreatmentPlan(request.getTreatmentPlan().trim());
        }
        if (request.getNotes() != null) {
            record.setNotes(request.getNotes().trim());
        }
        if (request.getIsFinalized() != null) {
            record.setIsFinalized(request.getIsFinalized());
        }

        MedicalRecord saved = medicalRecordRepository.save(record);
        MedicalRecord loaded = medicalRecordRepository.findByIdWithDetails(saved.getId()).orElse(saved);
        return MedicalRecordResponse.fromEntity(loaded);
    }

    /**
     * Returns all records visible to the authenticated patient (their own records only).
     */
    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> getPatientOwnRecords(String patientEmail) {
        PatientProfile patient = getPatientByEmail(patientEmail);
        return medicalRecordRepository.findAllByPatientIdWithDetails(patient.getId())
                .stream()
                .map(MedicalRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Returns a specific record for the authenticated patient, enforcing ownership.
     */
    @Transactional(readOnly = true)
    public MedicalRecordResponse getPatientOwnRecordById(String patientEmail, Long recordId) {
        PatientProfile patient = getPatientByEmail(patientEmail);
        MedicalRecord record = loadRecordWithDetails(recordId);
        if (!record.getPatient().getId().equals(patient.getId())) {
            throw new AccessDeniedException("Access denied to medical record ID: " + recordId);
        }
        return MedicalRecordResponse.fromEntity(record);
    }

    /**
     * Returns the amendment history for a finalized medical record.
     * Only the authoring doctor can view amendment history.
     */
    @Transactional(readOnly = true)
    public List<MedicalRecordAmendmentResponse> getAmendmentHistory(String doctorEmail, Long recordId) {
        DoctorProfile doctor = getDoctorByEmail(doctorEmail);
        MedicalRecord record = loadRecordWithDetails(recordId);
        if (!record.getDoctor().getId().equals(doctor.getId())) {
            throw new AccessDeniedException("Access denied to medical record ID: " + recordId);
        }
        return amendmentRepository.findAllByMedicalRecordIdOrderByCreatedAtDesc(recordId)
                .stream()
                .map(MedicalRecordAmendmentResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // ─── Private helpers ─────────────────────────────────────────────────────────

    private DoctorProfile getDoctorByEmail(String email) {
        return doctorProfileRepository.findByUserEmailWithUser(email)
                .orElseThrow(() -> new ProfileNotFoundException(
                        "Doctor profile not found for user: " + email));
    }

    private PatientProfile getPatientById(Long patientId) {
        return patientProfileRepository.findById(patientId)
                .orElseThrow(() -> new ProfileNotFoundException(
                        "Patient profile not found with ID: " + patientId));
    }

    private PatientProfile getPatientByEmail(String email) {
        return patientProfileRepository.findByUserEmailWithUser(email)
                .orElseThrow(() -> new ProfileNotFoundException(
                        "Patient profile not found for user: " + email));
    }

    private MedicalRecord loadRecordWithDetails(Long recordId) {
        return medicalRecordRepository.findByIdWithDetails(recordId)
                .orElseThrow(() -> new MedicalRecordNotFoundException(
                        "Medical record not found with ID: " + recordId));
    }
}
