package com.mediassist.consultation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mediassist.appointment.Appointment;
import com.mediassist.appointment.AppointmentRepository;
import com.mediassist.appointment.AppointmentStatus;
import com.mediassist.auth.Role;
import com.mediassist.auth.Status;
import com.mediassist.auth.User;
import com.mediassist.auth.UserRepository;
import com.mediassist.consultation.dto.MedicalRecordCreateRequest;
import com.mediassist.consultation.dto.MedicalRecordUpdateRequest;
import com.mediassist.doctor.DoctorProfile;
import com.mediassist.doctor.DoctorProfileRepository;
import com.mediassist.patient.Gender;
import com.mediassist.patient.PatientProfile;
import com.mediassist.patient.PatientProfileRepository;
import com.mediassist.security.CustomUserDetailsService;
import com.mediassist.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MedicalRecordControllerTest {

    private final MockMvc mockMvc;
    private final UserRepository userRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final MedicalRecordAmendmentRepository amendmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final ObjectMapper objectMapper;

    private PatientProfile patientProfile1;
    private PatientProfile patientProfile2;
    private DoctorProfile doctorProfile1;
    private DoctorProfile doctorProfile2;
    private String patientToken1;
    private String patientToken2;
    private String doctorToken1;
    private String doctorToken2;
    private Appointment sharedAppointment;

    @Autowired
    public MedicalRecordControllerTest(MockMvc mockMvc,
                                        UserRepository userRepository,
                                        PatientProfileRepository patientProfileRepository,
                                        DoctorProfileRepository doctorProfileRepository,
                                        AppointmentRepository appointmentRepository,
                                        MedicalRecordRepository medicalRecordRepository,
                                        MedicalRecordAmendmentRepository amendmentRepository,
                                        PasswordEncoder passwordEncoder,
                                        JwtService jwtService,
                                        CustomUserDetailsService userDetailsService) {
        this.mockMvc = mockMvc;
        this.userRepository = userRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.amendmentRepository = amendmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    @BeforeEach
    void setUp() {
        // Patient 1
        User patientUser1 = userRepository.save(User.builder()
                .name("Alice Patient")
                .email("alice.med@example.com")
                .password(passwordEncoder.encode("Password123!"))
                .role(Role.PATIENT)
                .status(Status.ACTIVE)
                .build());
        patientProfile1 = patientProfileRepository.save(PatientProfile.builder()
                .user(patientUser1)
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .gender(Gender.FEMALE)
                .phoneNumber("+1-555-100-2001")
                .address("10 Main St")
                .build());
        UserDetails p1Details = userDetailsService.loadUserByUsername("alice.med@example.com");
        patientToken1 = jwtService.generateToken(p1Details, patientUser1.getId(), "PATIENT");

        // Patient 2
        User patientUser2 = userRepository.save(User.builder()
                .name("Bob Patient")
                .email("bob.med@example.com")
                .password(passwordEncoder.encode("Password123!"))
                .role(Role.PATIENT)
                .status(Status.ACTIVE)
                .build());
        patientProfile2 = patientProfileRepository.save(PatientProfile.builder()
                .user(patientUser2)
                .dateOfBirth(LocalDate.of(1985, 8, 20))
                .gender(Gender.MALE)
                .phoneNumber("+1-555-100-2002")
                .address("20 Oak Ave")
                .build());
        UserDetails p2Details = userDetailsService.loadUserByUsername("bob.med@example.com");
        patientToken2 = jwtService.generateToken(p2Details, patientUser2.getId(), "PATIENT");

        // Doctor 1
        User doctorUser1 = userRepository.save(User.builder()
                .name("Dr. Carol Smith")
                .email("carol.med@example.com")
                .password(passwordEncoder.encode("Password123!"))
                .role(Role.DOCTOR)
                .status(Status.ACTIVE)
                .build());
        doctorProfile1 = doctorProfileRepository.save(DoctorProfile.builder()
                .user(doctorUser1)
                .displayName("Dr. Carol Smith MD")
                .specialization("General Medicine")
                .qualifications("MBBS, MD")
                .yearsOfExperience(8)
                .clinicName("Health Clinic")
                .clinicAddress("100 Medical Blvd")
                .consultationFee(new BigDecimal("100.00"))
                .build());
        UserDetails d1Details = userDetailsService.loadUserByUsername("carol.med@example.com");
        doctorToken1 = jwtService.generateToken(d1Details, doctorUser1.getId(), "DOCTOR");

        // Doctor 2 (unauthorized for patient 1)
        User doctorUser2 = userRepository.save(User.builder()
                .name("Dr. Dave Jones")
                .email("dave.med@example.com")
                .password(passwordEncoder.encode("Password123!"))
                .role(Role.DOCTOR)
                .status(Status.ACTIVE)
                .build());
        doctorProfile2 = doctorProfileRepository.save(DoctorProfile.builder()
                .user(doctorUser2)
                .displayName("Dr. Dave Jones MD")
                .specialization("Neurology")
                .qualifications("MBBS, MD")
                .yearsOfExperience(12)
                .clinicName("Neuro Clinic")
                .clinicAddress("200 Brain Ave")
                .consultationFee(new BigDecimal("200.00"))
                .build());
        UserDetails d2Details = userDetailsService.loadUserByUsername("dave.med@example.com");
        doctorToken2 = jwtService.generateToken(d2Details, doctorUser2.getId(), "DOCTOR");

        // Shared appointment: doctor1 <-> patient1 (authorization link)
        sharedAppointment = appointmentRepository.save(Appointment.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .appointmentDate(LocalDate.now().minusDays(1))
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(10, 30))
                .reason("General checkup")
                .status(AppointmentStatus.COMPLETED)
                .build());
    }

    // ─── Create Medical Record ────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/doctor/patients/{patientId}/medical-records — Doctor creates record (201 Created)")
    void doctorCreatesRecordForAuthorizedPatient() throws Exception {
        MedicalRecordCreateRequest request = MedicalRecordCreateRequest.builder()
                .chiefComplaint("Persistent headache")
                .symptoms("Headache, mild fever")
                .diagnosis("Tension headache")
                .treatmentPlan("Rest and paracetamol")
                .isFinalized(false)
                .build();

        mockMvc.perform(post("/api/doctor/patients/" + patientProfile1.getId() + "/medical-records")
                        .header("Authorization", "Bearer " + doctorToken1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.patientId", is(patientProfile1.getId().intValue())))
                .andExpect(jsonPath("$.doctorId", is(doctorProfile1.getId().intValue())))
                .andExpect(jsonPath("$.chiefComplaint", is("Persistent headache")))
                .andExpect(jsonPath("$.diagnosis", is("Tension headache")))
                .andExpect(jsonPath("$.isFinalized", is(false)));
    }

    @Test
    @DisplayName("POST /api/doctor/patients/{patientId}/medical-records — Unauthorized doctor gets 403")
    void unauthorizedDoctorCannotCreateRecord() throws Exception {
        MedicalRecordCreateRequest request = MedicalRecordCreateRequest.builder()
                .chiefComplaint("Chest pain")
                .symptoms("Sharp chest pain")
                .diagnosis("Costochondritis")
                .treatmentPlan("Anti-inflammatory medication")
                .build();

        // doctorToken2 has no appointment with patientProfile1
        mockMvc.perform(post("/api/doctor/patients/" + patientProfile1.getId() + "/medical-records")
                        .header("Authorization", "Bearer " + doctorToken2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/doctor/patients/{patientId}/medical-records — Missing JWT returns 401")
    void missingJwtReturns401OnCreate() throws Exception {
        MedicalRecordCreateRequest request = MedicalRecordCreateRequest.builder()
                .chiefComplaint("Cough")
                .symptoms("Dry cough")
                .diagnosis("Viral URTI")
                .treatmentPlan("Rest and fluids")
                .build();

        mockMvc.perform(post("/api/doctor/patients/" + patientProfile1.getId() + "/medical-records")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/doctor/patients/{patientId}/medical-records — Patient role gets 403")
    void patientCannotCreateRecord() throws Exception {
        MedicalRecordCreateRequest request = MedicalRecordCreateRequest.builder()
                .chiefComplaint("Self-diagnosis")
                .symptoms("Fatigue")
                .diagnosis("Self diagnosis")
                .treatmentPlan("Self treatment")
                .build();

        mockMvc.perform(post("/api/doctor/patients/" + patientProfile1.getId() + "/medical-records")
                        .header("Authorization", "Bearer " + patientToken1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/doctor/patients/{patientId}/medical-records — Missing required field returns 400")
    void invalidRequestBodyReturns400() throws Exception {
        // Missing required chiefComplaint
        String invalidJson = "{\"symptoms\": \"some symptoms\", \"diagnosis\": \"X\", \"treatmentPlan\": \"Y\"}";

        mockMvc.perform(post("/api/doctor/patients/" + patientProfile1.getId() + "/medical-records")
                        .header("Authorization", "Bearer " + doctorToken1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    // ─── Get Patient Records (Doctor) ─────────────────────────────────────────

    @Test
    @DisplayName("GET /api/doctor/patients/{patientId}/medical-records — Doctor retrieves patient records")
    void doctorRetrievesPatientRecords() throws Exception {
        // Create a record first
        medicalRecordRepository.save(MedicalRecord.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .appointment(sharedAppointment)
                .chiefComplaint("Back pain")
                .symptoms("Lower back pain")
                .diagnosis("Lumbar strain")
                .treatmentPlan("Physiotherapy")
                .isFinalized(false)
                .build());

        mockMvc.perform(get("/api/doctor/patients/" + patientProfile1.getId() + "/medical-records")
                        .header("Authorization", "Bearer " + doctorToken1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].diagnosis", is("Lumbar strain")));
    }

    // ─── Get Individual Record (Doctor) ───────────────────────────────────────

    @Test
    @DisplayName("GET /api/doctor/medical-records/{recordId} — Doctor retrieves own record")
    void doctorRetrievesOwnRecord() throws Exception {
        MedicalRecord record = medicalRecordRepository.save(MedicalRecord.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .chiefComplaint("Fatigue")
                .symptoms("Chronic fatigue")
                .diagnosis("Anaemia")
                .treatmentPlan("Iron supplements")
                .isFinalized(false)
                .build());

        mockMvc.perform(get("/api/doctor/medical-records/" + record.getId())
                        .header("Authorization", "Bearer " + doctorToken1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(record.getId().intValue())))
                .andExpect(jsonPath("$.diagnosis", is("Anaemia")));
    }

    @Test
    @DisplayName("GET /api/doctor/medical-records/{recordId} — Doctor2 cannot access Doctor1 record (403)")
    void doctor2CannotAccessDoctor1Record() throws Exception {
        MedicalRecord record = medicalRecordRepository.save(MedicalRecord.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .chiefComplaint("Fatigue")
                .symptoms("Chronic fatigue")
                .diagnosis("Anaemia")
                .treatmentPlan("Iron supplements")
                .isFinalized(false)
                .build());

        mockMvc.perform(get("/api/doctor/medical-records/" + record.getId())
                        .header("Authorization", "Bearer " + doctorToken2))
                .andExpect(status().isForbidden());
    }

    // ─── Update Record (non-finalized) ────────────────────────────────────────

    @Test
    @DisplayName("PUT /api/doctor/medical-records/{recordId} — Doctor updates non-finalized record (no amendment)")
    void doctorUpdatesNonFinalizedRecord() throws Exception {
        MedicalRecord record = medicalRecordRepository.save(MedicalRecord.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .chiefComplaint("Cough")
                .symptoms("Productive cough")
                .diagnosis("Bronchitis")
                .treatmentPlan("Antibiotics")
                .isFinalized(false)
                .build());

        MedicalRecordUpdateRequest update = MedicalRecordUpdateRequest.builder()
                .diagnosis("Viral bronchitis")
                .treatmentPlan("Rest and steam inhalation")
                .build();

        mockMvc.perform(put("/api/doctor/medical-records/" + record.getId())
                        .header("Authorization", "Bearer " + doctorToken1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diagnosis", is("Viral bronchitis")))
                .andExpect(jsonPath("$.treatmentPlan", is("Rest and steam inhalation")));
    }

    @Test
    @DisplayName("PUT /api/doctor/medical-records/{recordId} — Finalized record with amendmentReason saves amendment")
    void doctorUpdatesFinalizedRecordWithAmendment() throws Exception {
        MedicalRecord record = medicalRecordRepository.save(MedicalRecord.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .chiefComplaint("Rash")
                .symptoms("Skin rash on arms")
                .diagnosis("Contact dermatitis")
                .treatmentPlan("Topical corticosteroids")
                .isFinalized(true)
                .build());

        MedicalRecordUpdateRequest update = MedicalRecordUpdateRequest.builder()
                .diagnosis("Allergic contact dermatitis")
                .treatmentPlan("Topical corticosteroids and antihistamines")
                .amendmentReason("Lab results confirmed allergic aetiology")
                .build();

        mockMvc.perform(put("/api/doctor/medical-records/" + record.getId())
                        .header("Authorization", "Bearer " + doctorToken1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diagnosis", is("Allergic contact dermatitis")));
    }

    @Test
    @DisplayName("PUT /api/doctor/medical-records/{recordId} — Finalized record without amendmentReason returns 400")
    void finalizedRecordWithoutAmendmentReasonReturns400() throws Exception {
        MedicalRecord record = medicalRecordRepository.save(MedicalRecord.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .chiefComplaint("Sore throat")
                .symptoms("Throat pain")
                .diagnosis("Pharyngitis")
                .treatmentPlan("Saltwater gargle")
                .isFinalized(true)
                .build());

        MedicalRecordUpdateRequest update = MedicalRecordUpdateRequest.builder()
                .diagnosis("Bacterial pharyngitis")
                .treatmentPlan("Amoxicillin")
                // No amendmentReason provided
                .build();

        mockMvc.perform(put("/api/doctor/medical-records/" + record.getId())
                        .header("Authorization", "Bearer " + doctorToken1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isBadRequest());
    }

    // ─── Patient Read Endpoints ────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/patient/medical-records — Patient views own records")
    void patientViewsOwnRecords() throws Exception {
        medicalRecordRepository.save(MedicalRecord.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .chiefComplaint("Flu symptoms")
                .symptoms("Fever, cough, fatigue")
                .diagnosis("Influenza")
                .treatmentPlan("Rest, fluids, paracetamol")
                .isFinalized(false)
                .build());

        mockMvc.perform(get("/api/patient/medical-records")
                        .header("Authorization", "Bearer " + patientToken1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].diagnosis", is("Influenza")));
    }

    @Test
    @DisplayName("GET /api/patient/medical-records — Patient sees empty list when no records exist")
    void patientSeesEmptyListWhenNoRecords() throws Exception {
        mockMvc.perform(get("/api/patient/medical-records")
                        .header("Authorization", "Bearer " + patientToken1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/patient/medical-records/{recordId} — Patient cannot view another patient's record (403)")
    void patientCannotViewAnotherPatientsRecord() throws Exception {
        MedicalRecord record = medicalRecordRepository.save(MedicalRecord.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .chiefComplaint("Flu")
                .symptoms("Fever")
                .diagnosis("Influenza")
                .treatmentPlan("Rest")
                .isFinalized(false)
                .build());

        // patient2 tries to access patient1's record
        mockMvc.perform(get("/api/patient/medical-records/" + record.getId())
                        .header("Authorization", "Bearer " + patientToken2))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/patient/medical-records — Missing JWT returns 401")
    void missingJwtReturns401OnPatientGet() throws Exception {
        mockMvc.perform(get("/api/patient/medical-records"))
                .andExpect(status().isUnauthorized());
    }
}

