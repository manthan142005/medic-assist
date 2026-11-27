package com.mediassist.prescription;

import com.mediassist.prescription.dto.PrescriptionCreateRequest;
import com.mediassist.prescription.dto.PrescriptionResponse;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for doctor-facing prescription management endpoints.
 * All endpoints require the DOCTOR role; identity is derived from the JWT principal.
 */
@RestController
@RequestMapping("/api/doctor")
@PreAuthorize("hasRole('DOCTOR')")
public class DoctorPrescriptionController {

    private final PrescriptionService prescriptionService;

    @Autowired
    public DoctorPrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    /**
     * POST /api/doctor/medical-records/{recordId}/prescriptions
     * Creates a new prescription linked to the specified medical record.
     * Doctor must be the author of that medical record.
     */
    @PostMapping("/medical-records/{recordId}/prescriptions")
    public ResponseEntity<PrescriptionResponse> createPrescription(
            @PathVariable Long recordId,
            @Valid @RequestBody PrescriptionCreateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        PrescriptionResponse response = prescriptionService.createPrescription(
                userDetails.getUsername(), recordId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/doctor/medical-records/{recordId}/prescriptions
     * Returns all prescriptions for the specified medical record.
     */
    @GetMapping("/medical-records/{recordId}/prescriptions")
    public ResponseEntity<List<PrescriptionResponse>> getPrescriptionsForRecord(
            @PathVariable Long recordId,
            @AuthenticationPrincipal UserDetails userDetails) {
        List<PrescriptionResponse> prescriptions = prescriptionService.getPrescriptionsForRecord(
                userDetails.getUsername(), recordId);
        return ResponseEntity.ok(prescriptions);
    }

    /**
     * GET /api/doctor/prescriptions/{prescriptionId}
     * Returns a specific prescription for the requesting doctor.
     */
    @GetMapping("/prescriptions/{prescriptionId}")
    public ResponseEntity<PrescriptionResponse> getPrescription(
            @PathVariable Long prescriptionId,
            @AuthenticationPrincipal UserDetails userDetails) {
        PrescriptionResponse response = prescriptionService.getPrescriptionForDoctor(
                userDetails.getUsername(), prescriptionId);
        return ResponseEntity.ok(response);
    }
}
