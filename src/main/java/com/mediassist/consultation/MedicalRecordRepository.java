package com.mediassist.consultation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for MedicalRecord entity operations.
 */
@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    @Query("SELECT r FROM MedicalRecord r " +
           "JOIN FETCH r.patient p JOIN FETCH p.user " +
           "JOIN FETCH r.doctor d JOIN FETCH d.user " +
           "LEFT JOIN FETCH r.appointment " +
           "WHERE r.id = :id")
    Optional<MedicalRecord> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT r FROM MedicalRecord r " +
           "JOIN FETCH r.patient p JOIN FETCH p.user " +
           "JOIN FETCH r.doctor d JOIN FETCH d.user " +
           "LEFT JOIN FETCH r.appointment " +
           "WHERE r.patient.id = :patientId " +
           "ORDER BY r.consultationDateTime DESC")
    List<MedicalRecord> findAllByPatientIdWithDetails(@Param("patientId") Long patientId);

    @Query("SELECT r FROM MedicalRecord r " +
           "JOIN FETCH r.patient p JOIN FETCH p.user " +
           "JOIN FETCH r.doctor d JOIN FETCH d.user " +
           "LEFT JOIN FETCH r.appointment " +
           "WHERE r.doctor.id = :doctorId AND r.patient.id = :patientId " +
           "ORDER BY r.consultationDateTime DESC")
    List<MedicalRecord> findAllByDoctorIdAndPatientIdWithDetails(
            @Param("doctorId") Long doctorId, @Param("patientId") Long patientId);

    boolean existsByDoctorIdAndPatientId(Long doctorId, Long patientId);
}

