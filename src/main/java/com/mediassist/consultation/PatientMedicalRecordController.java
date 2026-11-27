package com.mediassist.consultation;

import com.mediassist.consultation.dto.MedicalRecordResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for patient-facing medical record read endpoints.
 * Patients can only view their own records. They cannot create or modify records.
 */
@RestController
@RequestMapping("/api/patient/medical-records")
@PreAuthorize("hasRole('PATIENT')")
public class PatientMedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    @Autowired
    public PatientMedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    /**
     * GET /api/patient/medical-records
     * Returns all medical records for the authenticated patient.
     */
    @GetMapping
    public ResponseEntity<List<MedicalRecordResponse>> getMyRecords(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<MedicalRecordResponse> records = medicalRecordService.getPatientOwnRecords(
                userDetails.getUsername());
        return ResponseEntity.ok(records);
    }

    /**
     * GET /api/patient/medical-records/{recordId}
     * Returns a specific medical record for the authenticated patient.
     * Patients can only access their own records.
     */
    @GetMapping("/{recordId}")
    public ResponseEntity<MedicalRecordResponse> getMyRecordById(
            @PathVariable Long recordId,
            @AuthenticationPrincipal UserDetails userDetails) {
        MedicalRecordResponse response = medicalRecordService.getPatientOwnRecordById(
                userDetails.getUsername(), recordId);
        return ResponseEntity.ok(response);
    }
}
