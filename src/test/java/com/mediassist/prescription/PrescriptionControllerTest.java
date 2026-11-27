package com.mediassist.prescription;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mediassist.appointment.Appointment;
import com.mediassist.appointment.AppointmentRepository;
import com.mediassist.appointment.AppointmentStatus;
import com.mediassist.auth.Role;
import com.mediassist.auth.Status;
import com.mediassist.auth.User;
import com.mediassist.auth.UserRepository;
import com.mediassist.consultation.MedicalRecord;
import com.mediassist.consultation.MedicalRecordRepository;
import com.mediassist.doctor.DoctorProfile;
import com.mediassist.doctor.DoctorProfileRepository;
import com.mediassist.patient.Gender;
import com.mediassist.patient.PatientProfile;
import com.mediassist.patient.PatientProfileRepository;
import com.mediassist.prescription.dto.PrescriptionCreateRequest;
import com.mediassist.prescription.dto.PrescriptionItemRequest;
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
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PrescriptionControllerTest {

    private final MockMvc mockMvc;
    private final UserRepository userRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionRepository prescriptionRepository;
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
    private MedicalRecord medicalRecord1;

    @Autowired
    public PrescriptionControllerTest(MockMvc mockMvc,
                                       UserRepository userRepository,
                                       PatientProfileRepository patientProfileRepository,
                                       DoctorProfileRepository doctorProfileRepository,
                                       AppointmentRepository appointmentRepository,
                                       MedicalRecordRepository medicalRecordRepository,
                                       PrescriptionRepository prescriptionRepository,
                                       PasswordEncoder passwordEncoder,
                                       JwtService jwtService,
                                       CustomUserDetailsService userDetailsService) {
        this.mockMvc = mockMvc;
        this.userRepository = userRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    @BeforeEach
    void setUp() {
        // Patient 1
        User patientUser1 = userRepository.save(User.builder()
                .name("Emma Patient")
                .email("emma.rx@example.com")
                .password(passwordEncoder.encode("Password123!"))
                .role(Role.PATIENT)
                .status(Status.ACTIVE)
                .build());
        patientProfile1 = patientProfileRepository.save(PatientProfile.builder()
                .user(patientUser1)
                .dateOfBirth(LocalDate.of(1988, 3, 10))
                .gender(Gender.FEMALE)
                .phoneNumber("+1-555-200-3001")
                .address("30 Elm St")
                .build());
        UserDetails p1Details = userDetailsService.loadUserByUsername("emma.rx@example.com");
        patientToken1 = jwtService.generateToken(p1Details, patientUser1.getId(), "PATIENT");

        // Patient 2
        User patientUser2 = userRepository.save(User.builder()
                .name("Frank Patient")
                .email("frank.rx@example.com")
                .password(passwordEncoder.encode("Password123!"))
                .role(Role.PATIENT)
                .status(Status.ACTIVE)
                .build());
        patientProfile2 = patientProfileRepository.save(PatientProfile.builder()
                .user(patientUser2)
                .dateOfBirth(LocalDate.of(1992, 7, 25))
                .gender(Gender.MALE)
                .phoneNumber("+1-555-200-3002")
                .address("40 Pine St")
                .build());
        UserDetails p2Details = userDetailsService.loadUserByUsername("frank.rx@example.com");
        patientToken2 = jwtService.generateToken(p2Details, patientUser2.getId(), "PATIENT");

        // Doctor 1
        User doctorUser1 = userRepository.save(User.builder()
                .name("Dr. Grace Lee")
                .email("grace.rx@example.com")
                .password(passwordEncoder.encode("Password123!"))
                .role(Role.DOCTOR)
                .status(Status.ACTIVE)
                .build());
        doctorProfile1 = doctorProfileRepository.save(DoctorProfile.builder()
                .user(doctorUser1)
                .displayName("Dr. Grace Lee MD")
                .specialization("Internal Medicine")
                .qualifications("MBBS, MD")
                .yearsOfExperience(10)
                .clinicName("Lee Medical Centre")
                .clinicAddress("500 Health Ave")
                .consultationFee(new BigDecimal("120.00"))
                .build());
        UserDetails d1Details = userDetailsService.loadUserByUsername("grace.rx@example.com");
        doctorToken1 = jwtService.generateToken(d1Details, doctorUser1.getId(), "DOCTOR");

        // Doctor 2 (different doctor, no relation to patient1's records)
        User doctorUser2 = userRepository.save(User.builder()
                .name("Dr. Henry Brown")
                .email("henry.rx@example.com")
                .password(passwordEncoder.encode("Password123!"))
                .role(Role.DOCTOR)
                .status(Status.ACTIVE)
                .build());
        doctorProfile2 = doctorProfileRepository.save(DoctorProfile.builder()
                .user(doctorUser2)
                .displayName("Dr. Henry Brown MD")
                .specialization("Cardiology")
                .qualifications("MBBS, MD")
                .yearsOfExperience(15)
                .clinicName("Heart Centre")
                .clinicAddress("600 Cardiac Blvd")
                .consultationFee(new BigDecimal("200.00"))
                .build());
        UserDetails d2Details = userDetailsService.loadUserByUsername("henry.rx@example.com");
        doctorToken2 = jwtService.generateToken(d2Details, doctorUser2.getId(), "DOCTOR");

        // Appointment linking doctor1 and patient1
        appointmentRepository.save(Appointment.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .appointmentDate(LocalDate.now().minusDays(2))
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(9, 30))
                .reason("Follow-up")
                .status(AppointmentStatus.COMPLETED)
                .build());

        // A medical record authored by doctor1 for patient1
        medicalRecord1 = medicalRecordRepository.save(MedicalRecord.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .chiefComplaint("Hypertension")
                .symptoms("High blood pressure, mild headache")
                .diagnosis("Essential hypertension")
                .treatmentPlan("Lifestyle modification and medication")
                .isFinalized(false)
                .build());
    }

    // ─── Create Prescription ──────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/doctor/medical-records/{recordId}/prescriptions — Doctor creates prescription (201)")
    void doctorCreatesPrescriptionWithMultipleItems() throws Exception {
        List<PrescriptionItemRequest> items = List.of(
                PrescriptionItemRequest.builder()
                        .medicineName("Amlodipine")
                        .dosage("5mg")
                        .frequency("Once daily")
                        .duration("30 days")
                        .route("Oral")
                        .instructions("Take in the morning")
                        .quantity(30)
                        .build(),
                PrescriptionItemRequest.builder()
                        .medicineName("Ramipril")
                        .dosage("2.5mg")
                        .frequency("Once daily")
                        .duration("30 days")
                        .route("Oral")
                        .instructions("Take at night")
                        .quantity(30)
                        .build()
        );

        PrescriptionCreateRequest request = PrescriptionCreateRequest.builder()
                .prescriptionDate(LocalDate.now())
                .generalInstructions("Monitor BP daily")
                .validityDays(30)
                .items(items)
                .build();

        mockMvc.perform(post("/api/doctor/medical-records/" + medicalRecord1.getId() + "/prescriptions")
                        .header("Authorization", "Bearer " + doctorToken1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.patientId", is(patientProfile1.getId().intValue())))
                .andExpect(jsonPath("$.doctorId", is(doctorProfile1.getId().intValue())))
                .andExpect(jsonPath("$.medicalRecordId", is(medicalRecord1.getId().intValue())))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].medicineName", is("Amlodipine")))
                .andExpect(jsonPath("$.items[1].medicineName", is("Ramipril")));
    }

    @Test
    @DisplayName("POST /api/doctor/medical-records/{recordId}/prescriptions — Doctor2 cannot prescribe for Doctor1 record (403)")
    void unauthorizedDoctorCannotCreatePrescription() throws Exception {
        List<PrescriptionItemRequest> items = List.of(
                PrescriptionItemRequest.builder()
                        .medicineName("Metoprolol")
                        .dosage("50mg")
                        .frequency("Twice daily")
                        .duration("14 days")
                        .build()
        );

        PrescriptionCreateRequest request = PrescriptionCreateRequest.builder()
                .items(items)
                .build();

        // doctorToken2 did not author medicalRecord1
        mockMvc.perform(post("/api/doctor/medical-records/" + medicalRecord1.getId() + "/prescriptions")
                        .header("Authorization", "Bearer " + doctorToken2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/doctor/medical-records/{recordId}/prescriptions — Patient cannot create prescription (403)")
    void patientCannotCreatePrescription() throws Exception {
        List<PrescriptionItemRequest> items = List.of(
                PrescriptionItemRequest.builder()
                        .medicineName("Aspirin")
                        .dosage("100mg")
                        .frequency("Once daily")
                        .duration("7 days")
                        .build()
        );

        PrescriptionCreateRequest request = PrescriptionCreateRequest.builder()
                .items(items)
                .build();

        mockMvc.perform(post("/api/doctor/medical-records/" + medicalRecord1.getId() + "/prescriptions")
                        .header("Authorization", "Bearer " + patientToken1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/doctor/medical-records/{recordId}/prescriptions — Missing items returns 400")
    void prescriptionWithNoItemsReturns400() throws Exception {
        // No items provided
        String invalidJson = "{\"generalInstructions\": \"some instructions\", \"validityDays\": 30}";

        mockMvc.perform(post("/api/doctor/medical-records/" + medicalRecord1.getId() + "/prescriptions")
                        .header("Authorization", "Bearer " + doctorToken1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/doctor/medical-records/{recordId}/prescriptions — Missing JWT returns 401")
    void missingJwtReturns401OnPrescriptionCreate() throws Exception {
        List<PrescriptionItemRequest> items = List.of(
                PrescriptionItemRequest.builder()
                        .medicineName("Paracetamol")
                        .dosage("500mg")
                        .frequency("TDS")
                        .duration("5 days")
                        .build()
        );
        PrescriptionCreateRequest request = PrescriptionCreateRequest.builder().items(items).build();

        mockMvc.perform(post("/api/doctor/medical-records/" + medicalRecord1.getId() + "/prescriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // ─── Get Prescriptions (Doctor) ───────────────────────────────────────────

    @Test
    @DisplayName("GET /api/doctor/medical-records/{recordId}/prescriptions — Doctor retrieves prescriptions for record")
    void doctorRetrievesPrescriptionsForRecord() throws Exception {
        // Create prescription directly in repo
        PrescriptionItem item = PrescriptionItem.builder()
                .medicineName("Lisinopril")
                .dosage("10mg")
                .frequency("Once daily")
                .duration("30 days")
                .build();
        Prescription prescription = Prescription.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .medicalRecord(medicalRecord1)
                .prescriptionDate(LocalDate.now())
                .validityDays(30)
                .status(PrescriptionStatus.ACTIVE)
                .build();
        prescription.addItem(item);
        prescriptionRepository.save(prescription);

        mockMvc.perform(get("/api/doctor/medical-records/" + medicalRecord1.getId() + "/prescriptions")
                        .header("Authorization", "Bearer " + doctorToken1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].items", hasSize(1)))
                .andExpect(jsonPath("$[0].items[0].medicineName", is("Lisinopril")));
    }

    @Test
    @DisplayName("GET /api/doctor/prescriptions/{prescriptionId} — Doctor retrieves own prescription")
    void doctorRetrievesOwnPrescription() throws Exception {
        PrescriptionItem item = PrescriptionItem.builder()
                .medicineName("Metformin")
                .dosage("500mg")
                .frequency("Twice daily")
                .duration("90 days")
                .build();
        Prescription prescription = Prescription.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .medicalRecord(medicalRecord1)
                .prescriptionDate(LocalDate.now())
                .validityDays(90)
                .status(PrescriptionStatus.ACTIVE)
                .build();
        prescription.addItem(item);
        Prescription saved = prescriptionRepository.save(prescription);

        mockMvc.perform(get("/api/doctor/prescriptions/" + saved.getId())
                        .header("Authorization", "Bearer " + doctorToken1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(saved.getId().intValue())))
                .andExpect(jsonPath("$.items[0].medicineName", is("Metformin")));
    }

    @Test
    @DisplayName("GET /api/doctor/prescriptions/{prescriptionId} — Doctor2 cannot access Doctor1 prescription (403)")
    void doctor2CannotAccessDoctor1Prescription() throws Exception {
        PrescriptionItem item = PrescriptionItem.builder()
                .medicineName("Atorvastatin")
                .dosage("20mg")
                .frequency("Once daily")
                .duration("30 days")
                .build();
        Prescription prescription = Prescription.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .medicalRecord(medicalRecord1)
                .prescriptionDate(LocalDate.now())
                .validityDays(30)
                .status(PrescriptionStatus.ACTIVE)
                .build();
        prescription.addItem(item);
        Prescription saved = prescriptionRepository.save(prescription);

        mockMvc.perform(get("/api/doctor/prescriptions/" + saved.getId())
                        .header("Authorization", "Bearer " + doctorToken2))
                .andExpect(status().isForbidden());
    }

    // ─── Patient Prescription Endpoints ───────────────────────────────────────

    @Test
    @DisplayName("GET /api/patient/prescriptions — Patient views own prescriptions")
    void patientViewsOwnPrescriptions() throws Exception {
        PrescriptionItem item = PrescriptionItem.builder()
                .medicineName("Cetirizine")
                .dosage("10mg")
                .frequency("Once daily")
                .duration("7 days")
                .build();
        Prescription prescription = Prescription.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .medicalRecord(medicalRecord1)
                .prescriptionDate(LocalDate.now())
                .validityDays(7)
                .status(PrescriptionStatus.ACTIVE)
                .build();
        prescription.addItem(item);
        prescriptionRepository.save(prescription);

        mockMvc.perform(get("/api/patient/prescriptions")
                        .header("Authorization", "Bearer " + patientToken1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].items[0].medicineName", is("Cetirizine")));
    }

    @Test
    @DisplayName("GET /api/patient/prescriptions/{prescriptionId} — Patient2 cannot access Patient1 prescription (403)")
    void patient2CannotAccessPatient1Prescription() throws Exception {
        PrescriptionItem item = PrescriptionItem.builder()
                .medicineName("Omeprazole")
                .dosage("20mg")
                .frequency("Once daily")
                .duration("14 days")
                .build();
        Prescription prescription = Prescription.builder()
                .patient(patientProfile1)
                .doctor(doctorProfile1)
                .medicalRecord(medicalRecord1)
                .prescriptionDate(LocalDate.now())
                .validityDays(14)
                .status(PrescriptionStatus.ACTIVE)
                .build();
        prescription.addItem(item);
        Prescription saved = prescriptionRepository.save(prescription);

        // patientToken2 tries to access patient1's prescription
        mockMvc.perform(get("/api/patient/prescriptions/" + saved.getId())
                        .header("Authorization", "Bearer " + patientToken2))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/patient/prescriptions — Missing JWT returns 401")
    void missingJwtReturns401OnPatientPrescriptions() throws Exception {
        mockMvc.perform(get("/api/patient/prescriptions"))
                .andExpect(status().isUnauthorized());
    }
}

