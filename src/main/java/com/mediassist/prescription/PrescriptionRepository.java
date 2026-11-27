package com.mediassist.prescription;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Prescription entity operations.
 */
@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    @Query("SELECT p FROM Prescription p " +
           "JOIN FETCH p.patient pat JOIN FETCH pat.user " +
           "JOIN FETCH p.doctor doc JOIN FETCH doc.user " +
           "JOIN FETCH p.medicalRecord " +
           "LEFT JOIN FETCH p.items " +
           "WHERE p.id = :id")
    Optional<Prescription> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT DISTINCT p FROM Prescription p " +
           "JOIN FETCH p.patient pat JOIN FETCH pat.user " +
           "JOIN FETCH p.doctor doc JOIN FETCH doc.user " +
           "JOIN FETCH p.medicalRecord " +
           "LEFT JOIN FETCH p.items " +
           "WHERE p.patient.id = :patientId " +
           "ORDER BY p.prescriptionDate DESC, p.createdAt DESC")
    List<Prescription> findAllByPatientIdWithDetails(@Param("patientId") Long patientId);

    @Query("SELECT DISTINCT p FROM Prescription p " +
           "JOIN FETCH p.patient pat JOIN FETCH pat.user " +
           "JOIN FETCH p.doctor doc JOIN FETCH doc.user " +
           "JOIN FETCH p.medicalRecord " +
           "LEFT JOIN FETCH p.items " +
           "WHERE p.medicalRecord.id = :recordId " +
           "ORDER BY p.prescriptionDate DESC, p.createdAt DESC")
    List<Prescription> findAllByMedicalRecordIdWithDetails(@Param("recordId") Long recordId);

    @Query("SELECT DISTINCT p FROM Prescription p " +
           "JOIN FETCH p.patient pat JOIN FETCH pat.user " +
           "JOIN FETCH p.doctor doc JOIN FETCH doc.user " +
           "JOIN FETCH p.medicalRecord " +
           "LEFT JOIN FETCH p.items " +
           "WHERE p.doctor.id = :doctorId " +
           "ORDER BY p.prescriptionDate DESC, p.createdAt DESC")
    List<Prescription> findAllByDoctorIdWithDetails(@Param("doctorId") Long doctorId);
}

