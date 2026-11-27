package com.mediassist.consultation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for MedicalDocument entity operations.
 */
@Repository
public interface MedicalDocumentRepository extends JpaRepository<MedicalDocument, Long> {

    @Query("SELECT d FROM MedicalDocument d " +
           "JOIN FETCH d.patient p JOIN FETCH p.user " +
           "LEFT JOIN FETCH d.doctor doc LEFT JOIN FETCH doc.user " +
           "WHERE d.id = :id")
    Optional<MedicalDocument> findByIdWithDetails(@Param("id") Long id);

    List<MedicalDocument> findAllByPatientIdOrderByCreatedAtDesc(Long patientId);

    List<MedicalDocument> findAllByMedicalRecordIdOrderByCreatedAtDesc(Long medicalRecordId);
}

