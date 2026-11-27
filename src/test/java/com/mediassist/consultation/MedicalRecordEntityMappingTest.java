package com.mediassist.consultation;

import com.mediassist.auth.Role;
import com.mediassist.auth.Status;
import com.mediassist.auth.User;
import com.mediassist.auth.UserRepository;
import com.mediassist.doctor.DoctorProfile;
import com.mediassist.doctor.DoctorProfileRepository;
import com.mediassist.patient.Gender;
import com.mediassist.patient.PatientProfile;
import com.mediassist.patient.PatientProfileRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Entity mapping tests for MedicalRecord, MedicalRecordAmendment, and MedicalDocument.
 * Verifies that all fields persist and reload correctly via JPA.
 */
@SpringBootTest
@Transactional
class MedicalRecordEntityMappingTest {

    private final UserRepository userRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final MedicalRecordAmendmentRepository amendmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public MedicalRecordEntityMappingTest(UserRepository userRepository,
                                           PatientProfileRepository patientProfileRepository,
                                           DoctorProfileRepository doctorProfileRepository,
                                           MedicalRecordRepository medicalRecordRepository,
                                           MedicalRecordAmendmentRepository amendmentRepository,
                                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.amendmentRepository = amendmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private PatientProfile createPatient(String name, String email) {
        User user = userRepository.save(User.builder()
                .name(name)
                .email(email)
                .password(passwordEncoder.encode("Test123!"))
                .role(Role.PATIENT)
                .status(Status.ACTIVE)
                .build());
        return patientProfileRepository.save(PatientProfile.builder()
                .user(user)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(Gender.MALE)
                .phoneNumber("+1-555-000-0001")
                .address("1 Test St")
                .build());
    }

    private DoctorProfile createDoctor(String name, String email) {
        User user = userRepository.save(User.builder()
                .name(name)
                .email(email)
                .password(passwordEncoder.encode("Test123!"))
                .role(Role.DOCTOR)
                .status(Status.ACTIVE)
                .build());
        return doctorProfileRepository.save(DoctorProfile.builder()
                .user(user)
                .displayName(name + " MD")
                .specialization("General Medicine")
                .qualifications("MBBS")
                .yearsOfExperience(5)
                .clinicName("Test Clinic")
                .clinicAddress("2 Clinic Rd")
                .consultationFee(new BigDecimal("50.00"))
                .build());
    }

    @Test
    @DisplayName("MedicalRecord — all fields persist and reload correctly")
    void medicalRecordAllFieldsPersistCorrectly() {
        PatientProfile patient = createPatient("Test Patient Entity", "entity.patient@test.com");
        DoctorProfile doctor = createDoctor("Dr. Entity Test", "entity.doctor@test.com");

        MedicalRecord record = MedicalRecord.builder()
                .patient(patient)
                .doctor(doctor)
                .chiefComplaint("Persistent cough")
                .symptoms("Dry cough for 2 weeks, mild fever")
                .clinicalObservations("Chest clear on auscultation")
                .diagnosis("Viral URTI")
                .treatmentPlan("Symptomatic treatment")
                .notes("Review in 1 week if no improvement")
                .isFinalized(false)
                .build();

        MedicalRecord saved = medicalRecordRepository.save(record);
        medicalRecordRepository.flush();

        MedicalRecord loaded = medicalRecordRepository.findByIdWithDetails(saved.getId()).orElseThrow();

        assertThat(loaded.getId()).isNotNull();
        assertThat(loaded.getPatient().getId()).isEqualTo(patient.getId());
        assertThat(loaded.getDoctor().getId()).isEqualTo(doctor.getId());
        assertThat(loaded.getChiefComplaint()).isEqualTo("Persistent cough");
        assertThat(loaded.getSymptoms()).isEqualTo("Dry cough for 2 weeks, mild fever");
        assertThat(loaded.getClinicalObservations()).isEqualTo("Chest clear on auscultation");
        assertThat(loaded.getDiagnosis()).isEqualTo("Viral URTI");
        assertThat(loaded.getTreatmentPlan()).isEqualTo("Symptomatic treatment");
        assertThat(loaded.getNotes()).isEqualTo("Review in 1 week if no improvement");
        assertThat(loaded.getIsFinalized()).isFalse();
        assertThat(loaded.getCreatedAt()).isNotNull();
        assertThat(loaded.getUpdatedAt()).isNotNull();
        assertThat(loaded.getAppointment()).isNull();
    }

    @Test
    @DisplayName("MedicalRecord — isFinalized defaults to false when not set")
    void medicalRecordIsFinalizedDefaultsFalse() {
        PatientProfile patient = createPatient("Default Patient", "default.patient@test.com");
        DoctorProfile doctor = createDoctor("Dr. Default", "default.doctor@test.com");

        MedicalRecord record = MedicalRecord.builder()
                .patient(patient)
                .doctor(doctor)
                .chiefComplaint("Headache")
                .symptoms("Frontal headache")
                .diagnosis("Tension headache")
                .treatmentPlan("Paracetamol")
                .build();

        MedicalRecord saved = medicalRecordRepository.save(record);
        assertThat(saved.getIsFinalized()).isFalse();
    }

    @Test
    @DisplayName("MedicalRecord — consultationDateTime auto-set via @PrePersist when null")
    void medicalRecordConsultationDateTimeAutoSet() {
        PatientProfile patient = createPatient("Time Patient", "time.patient@test.com");
        DoctorProfile doctor = createDoctor("Dr. Time", "time.doctor@test.com");

        MedicalRecord record = MedicalRecord.builder()
                .patient(patient)
                .doctor(doctor)
                .chiefComplaint("Joint pain")
                .symptoms("Knee joint pain")
                .diagnosis("Osteoarthritis")
                .treatmentPlan("Physiotherapy")
                .build();

        MedicalRecord saved = medicalRecordRepository.save(record);
        assertThat(saved.getConsultationDateTime()).isNotNull();
    }

    @Test
    @DisplayName("MedicalRecordAmendment — persists and links to parent record correctly")
    void medicalRecordAmendmentPersistsCorrectly() {
        PatientProfile patient = createPatient("Amend Patient", "amend.patient@test.com");
        DoctorProfile doctor = createDoctor("Dr. Amend", "amend.doctor@test.com");

        MedicalRecord record = medicalRecordRepository.save(MedicalRecord.builder()
                .patient(patient)
                .doctor(doctor)
                .chiefComplaint("Rash")
                .symptoms("Skin rash")
                .diagnosis("Contact dermatitis")
                .treatmentPlan("Topical cream")
                .isFinalized(true)
                .build());

        MedicalRecordAmendment amendment = MedicalRecordAmendment.builder()
                .medicalRecord(record)
                .doctor(doctor)
                .amendmentReason("Lab results updated")
                .previousDiagnosis("Contact dermatitis")
                .newDiagnosis("Allergic contact dermatitis")
                .previousTreatmentPlan("Topical cream")
                .newTreatmentPlan("Topical cream + antihistamine")
                .amendmentNotes("Allergen identified from patch test")
                .build();

        MedicalRecordAmendment savedAmendment = amendmentRepository.save(amendment);
        medicalRecordRepository.flush();

        assertThat(savedAmendment.getId()).isNotNull();
        assertThat(savedAmendment.getMedicalRecord().getId()).isEqualTo(record.getId());
        assertThat(savedAmendment.getDoctor().getId()).isEqualTo(doctor.getId());
        assertThat(savedAmendment.getAmendmentReason()).isEqualTo("Lab results updated");
        assertThat(savedAmendment.getPreviousDiagnosis()).isEqualTo("Contact dermatitis");
        assertThat(savedAmendment.getNewDiagnosis()).isEqualTo("Allergic contact dermatitis");
        assertThat(savedAmendment.getCreatedAt()).isNotNull();

        // Verify retrieval via repository query
        var amendments = amendmentRepository.findAllByMedicalRecordIdOrderByCreatedAtDesc(record.getId());
        assertThat(amendments).hasSize(1);
        assertThat(amendments.get(0).getAmendmentReason()).isEqualTo("Lab results updated");
    }

    @Test
    @DisplayName("MedicalRecord — patient and doctor associations load via JOIN FETCH")
    void medicalRecordJoinFetchLoadsAssociations() {
        PatientProfile patient = createPatient("JF Patient", "jf.patient@test.com");
        DoctorProfile doctor = createDoctor("Dr. JF", "jf.doctor@test.com");

        MedicalRecord record = medicalRecordRepository.save(MedicalRecord.builder()
                .patient(patient)
                .doctor(doctor)
                .chiefComplaint("Allergy")
                .symptoms("Sneezing, watery eyes")
                .diagnosis("Allergic rhinitis")
                .treatmentPlan("Antihistamines")
                .isFinalized(false)
                .build());

        MedicalRecord loaded = medicalRecordRepository.findByIdWithDetails(record.getId()).orElseThrow();

        // These should not throw LazyInitializationException
        assertThat(loaded.getPatient().getUser().getEmail()).isEqualTo("jf.patient@test.com");
        assertThat(loaded.getDoctor().getUser().getEmail()).isEqualTo("jf.doctor@test.com");
        assertThat(loaded.getDoctor().getDisplayName()).isEqualTo("Dr. JF MD");
    }

    @Test
    @DisplayName("MedicalRecord — findAllByPatientIdWithDetails returns records in descending order")
    void findAllByPatientIdWithDetailsOrderedDescending() {
        PatientProfile patient = createPatient("Order Patient", "order.patient@test.com");
        DoctorProfile doctor = createDoctor("Dr. Order", "order.doctor@test.com");

        // Save two records; @PrePersist sets consultationDateTime to now()
        medicalRecordRepository.save(MedicalRecord.builder()
                .patient(patient).doctor(doctor)
                .chiefComplaint("First visit").symptoms("Cough").diagnosis("URTI").treatmentPlan("Rest")
                .build());

        medicalRecordRepository.save(MedicalRecord.builder()
                .patient(patient).doctor(doctor)
                .chiefComplaint("Second visit").symptoms("Fever").diagnosis("Flu").treatmentPlan("Paracetamol")
                .build());

        var records = medicalRecordRepository.findAllByPatientIdWithDetails(patient.getId());
        assertThat(records).hasSize(2);
        // Both records exist — ordering is by consultationDateTime DESC
        assertThat(records.get(0).getCreatedAt()).isAfterOrEqualTo(records.get(1).getCreatedAt());
    }
}

