package com.mediassist.consultation;

import com.mediassist.consultation.dto.MedicalRecordAmendmentResponse;
import com.mediassist.consultation.dto.MedicalRecordCreateRequest;
import com.mediassist.consultation.dto.MedicalRecordResponse;
import com.mediassist.consultation.dto.MedicalRecordUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for doctor-facing medical record management endpoints.
 * All endpoints require the DOCTOR role; identity is derived from the JWT principal.
 */
@RestController
@RequestMapping("/api/doctor")
@PreAuthorize("hasRole('DOCTOR')")
public class DoctorMedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    @Autowired
    public DoctorMedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    /**
     * POST /api/doctor/patients/{patientId}/medical-records
     * Creates a clinical medical record for the specified patient.
     * Doctor must have an existing appointment with the patient.
     */
    @PostMapping("/patients/{patientId}/medical-records")
    public ResponseEntity<MedicalRecordResponse> createMedicalRecord(
            @PathVariable Long patientId,
            @Valid @RequestBody MedicalRecordCreateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        MedicalRecordResponse response = medicalRecordService.createMedicalRecord(
                userDetails.getUsername(), patientId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/doctor/patients/{patientId}/medical-records
     * Returns all records this doctor has authored for the specified patient.
     */
    @GetMapping("/patients/{patientId}/medical-records")
    public ResponseEntity<List<MedicalRecordResponse>> getPatientRecords(
            @PathVariable Long patientId,
            @AuthenticationPrincipal UserDetails userDetails) {
        List<MedicalRecordResponse> records = medicalRecordService.getPatientRecordsForDoctor(
                userDetails.getUsername(), patientId);
        return ResponseEntity.ok(records);
    }

    /**
     * GET /api/doctor/medical-records/{recordId}
     * Returns a specific medical record authored by this doctor.
     */
    @GetMapping("/medical-records/{recordId}")
    public ResponseEntity<MedicalRecordResponse> getRecord(
            @PathVariable Long recordId,
            @AuthenticationPrincipal UserDetails userDetails) {
        MedicalRecordResponse response = medicalRecordService.getRecordForDoctor(
                userDetails.getUsername(), recordId);
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/doctor/medical-records/{recordId}
     * Updates an existing record. Finalized records require an amendmentReason.
     */
    @PutMapping("/medical-records/{recordId}")
    public ResponseEntity<MedicalRecordResponse> updateRecord(
            @PathVariable Long recordId,
            @Valid @RequestBody MedicalRecordUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        MedicalRecordResponse response = medicalRecordService.updateRecord(
                userDetails.getUsername(), recordId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/doctor/medical-records/{recordId}/amendments
     * Returns the amendment audit trail for a finalized medical record.
     */
    @GetMapping("/medical-records/{recordId}/amendments")
    public ResponseEntity<List<MedicalRecordAmendmentResponse>> getAmendmentHistory(
            @PathVariable Long recordId,
            @AuthenticationPrincipal UserDetails userDetails) {
        List<MedicalRecordAmendmentResponse> history = medicalRecordService.getAmendmentHistory(
                userDetails.getUsername(), recordId);
        return ResponseEntity.ok(history);
    }
}
