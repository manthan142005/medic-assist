package com.mediassist.prescription;

import com.mediassist.consultation.MedicalRecord;
import com.mediassist.consultation.MedicalRecordRepository;
import com.mediassist.doctor.DoctorProfile;
import com.mediassist.doctor.DoctorProfileRepository;
import com.mediassist.exception.MedicalRecordNotFoundException;
import com.mediassist.exception.PrescriptionNotFoundException;
import com.mediassist.exception.ProfileNotFoundException;
import com.mediassist.patient.PatientProfile;
import com.mediassist.patient.PatientProfileRepository;
import com.mediassist.prescription.dto.PrescriptionCreateRequest;
import com.mediassist.prescription.dto.PrescriptionItemRequest;
import com.mediassist.prescription.dto.PrescriptionResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing prescription creation and retrieval.
 * Prescriptions are exclusively doctor-authored and linked to a clinical medical record.
 * No AI prescription generation, no automatic medication suggestions.
 */
@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PatientProfileRepository patientProfileRepository;

    @Autowired
    public PrescriptionService(PrescriptionRepository prescriptionRepository,
                                MedicalRecordRepository medicalRecordRepository,
                                DoctorProfileRepository doctorProfileRepository,
                                PatientProfileRepository patientProfileRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.patientProfileRepository = patientProfileRepository;
    }

    /**
     * Creates a prescription linked to an existing medical record.
     * The requesting doctor must be the author of that medical record.
     * Doctor identity is derived from the JWT principal — never from request body.
     */
    @Transactional
    public PrescriptionResponse createPrescription(String doctorEmail, Long recordId,
                                                    PrescriptionCreateRequest request) {
        DoctorProfile doctor = getDoctorByEmail(doctorEmail);
        MedicalRecord medicalRecord = medicalRecordRepository.findByIdWithDetails(recordId)
                .orElseThrow(() -> new MedicalRecordNotFoundException(
                        "Medical record not found with ID: " + recordId));

        if (!medicalRecord.getDoctor().getId().equals(doctor.getId())) {
            throw new AccessDeniedException(
                    "Doctor is not authorized to prescribe for medical record ID: " + recordId);
        }

        PatientProfile patient = medicalRecord.getPatient();

        List<PrescriptionItem> items = new ArrayList<>();
        if (request.getItems() != null) {
            for (PrescriptionItemRequest itemReq : request.getItems()) {
                PrescriptionItem item = PrescriptionItem.builder()
                        .medicineName(itemReq.getMedicineName().trim())
                        .dosage(itemReq.getDosage().trim())
                        .frequency(itemReq.getFrequency().trim())
                        .duration(itemReq.getDuration().trim())
                        .route(itemReq.getRoute() != null ? itemReq.getRoute().trim() : null)
                        .instructions(itemReq.getInstructions() != null
                                ? itemReq.getInstructions().trim() : null)
                        .quantity(itemReq.getQuantity())
                        .build();
                items.add(item);
            }
        }

        Prescription prescription = Prescription.builder()
                .patient(patient)
                .doctor(doctor)
                .medicalRecord(medicalRecord)
                .prescriptionDate(request.getPrescriptionDate())
                .generalInstructions(request.getGeneralInstructions() != null
                        ? request.getGeneralInstructions().trim() : null)
                .validityDays(request.getValidityDays() != null ? request.getValidityDays() : 30)
                .status(PrescriptionStatus.ACTIVE)
                .items(items)
                .build();

        Prescription saved = prescriptionRepository.save(prescription);
        // Reload with JOIN FETCH to populate lazy associations for DTO mapping
        Prescription loaded = prescriptionRepository.findByIdWithDetails(saved.getId()).orElse(saved);
        return PrescriptionResponse.fromEntity(loaded);
    }

    /**
     * Returns all prescriptions for a given medical record.
     * Doctor must be the author of that medical record.
     */
    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getPrescriptionsForRecord(String doctorEmail, Long recordId) {
        DoctorProfile doctor = getDoctorByEmail(doctorEmail);
        MedicalRecord medicalRecord = medicalRecordRepository.findByIdWithDetails(recordId)
                .orElseThrow(() -> new MedicalRecordNotFoundException(
                        "Medical record not found with ID: " + recordId));
        if (!medicalRecord.getDoctor().getId().equals(doctor.getId())) {
            throw new AccessDeniedException(
                    "Access denied to prescriptions for medical record ID: " + recordId);
        }
        return prescriptionRepository.findAllByMedicalRecordIdWithDetails(recordId)
                .stream()
                .map(PrescriptionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a single prescription by ID for the requesting doctor.
     * Verifies the prescription belongs to this doctor.
     */
    @Transactional(readOnly = true)
    public PrescriptionResponse getPrescriptionForDoctor(String doctorEmail, Long prescriptionId) {
        DoctorProfile doctor = getDoctorByEmail(doctorEmail);
        Prescription prescription = loadPrescriptionWithDetails(prescriptionId);
        if (!prescription.getDoctor().getId().equals(doctor.getId())) {
            throw new AccessDeniedException("Access denied to prescription ID: " + prescriptionId);
        }
        return PrescriptionResponse.fromEntity(prescription);
    }

    /**
     * Returns all prescriptions for the authenticated patient.
     * Patient identity is derived from JWT — only their own prescriptions are returned.
     */
    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getPatientPrescriptions(String patientEmail) {
        PatientProfile patient = getPatientByEmail(patientEmail);
        return prescriptionRepository.findAllByPatientIdWithDetails(patient.getId())
                .stream()
                .map(PrescriptionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Returns a specific prescription for the authenticated patient, enforcing ownership.
     */
    @Transactional(readOnly = true)
    public PrescriptionResponse getPatientPrescriptionById(String patientEmail, Long prescriptionId) {
        PatientProfile patient = getPatientByEmail(patientEmail);
        Prescription prescription = loadPrescriptionWithDetails(prescriptionId);
        if (!prescription.getPatient().getId().equals(patient.getId())) {
            throw new AccessDeniedException("Access denied to prescription ID: " + prescriptionId);
        }
        return PrescriptionResponse.fromEntity(prescription);
    }

    // ─── Private helpers ─────────────────────────────────────────────────────────

    private DoctorProfile getDoctorByEmail(String email) {
        return doctorProfileRepository.findByUserEmailWithUser(email)
                .orElseThrow(() -> new ProfileNotFoundException(
                        "Doctor profile not found for user: " + email));
    }

    private PatientProfile getPatientByEmail(String email) {
        return patientProfileRepository.findByUserEmailWithUser(email)
                .orElseThrow(() -> new ProfileNotFoundException(
                        "Patient profile not found for user: " + email));
    }

    private Prescription loadPrescriptionWithDetails(Long id) {
        return prescriptionRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new PrescriptionNotFoundException(
                        "Prescription not found with ID: " + id));
    }
}
