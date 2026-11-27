package com.mediassist.prescription;

import com.mediassist.prescription.dto.PrescriptionResponse;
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
 * REST controller for patient-facing prescription read endpoints.
 * Patients can only view their own prescriptions. They cannot create or modify prescriptions.
 */
@RestController
@RequestMapping("/api/patient/prescriptions")
@PreAuthorize("hasRole('PATIENT')")
public class PatientPrescriptionController {

    private final PrescriptionService prescriptionService;

    @Autowired
    public PatientPrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    /**
     * GET /api/patient/prescriptions
     * Returns all prescriptions for the authenticated patient.
     */
    @GetMapping
    public ResponseEntity<List<PrescriptionResponse>> getMyPrescriptions(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<PrescriptionResponse> prescriptions = prescriptionService.getPatientPrescriptions(
                userDetails.getUsername());
        return ResponseEntity.ok(prescriptions);
    }

    /**
     * GET /api/patient/prescriptions/{prescriptionId}
     * Returns a specific prescription for the authenticated patient.
     * Patients can only access their own prescriptions.
     */
    @GetMapping("/{prescriptionId}")
    public ResponseEntity<PrescriptionResponse> getMyPrescriptionById(
            @PathVariable Long prescriptionId,
            @AuthenticationPrincipal UserDetails userDetails) {
        PrescriptionResponse response = prescriptionService.getPatientPrescriptionById(
                userDetails.getUsername(), prescriptionId);
        return ResponseEntity.ok(response);
    }
}
