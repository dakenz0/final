package com.example.demo.service;

import com.example.demo.dto.request.MedicalRecordRequestDto;
import com.example.demo.dto.response.MedicalRecordResponseDto;
import com.example.demo.entity.*;
import com.example.demo.repo.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MedicalRecordServiceTest {

    @Autowired
    private MedicalRecordService medicalRecordService;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private ScheduleSlotRepository scheduleSlotRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    private static final LocalDate TEST_DATE = LocalDate.of(2026, 1, 25);
    private static final LocalTime START_TIME = LocalTime.of(11, 0);
    private static final LocalTime END_TIME = LocalTime.of(12, 0);
    private static final String DIAGNOSIS = "Грипп";
    private static final String TREATMENT = "Постельный режим";
    private static final String NOTES = "Пить больше жидкости";

    private Patient createTestPatient() {
        User user = new User();
        user.setEmail("medpatient_" + System.nanoTime() + "@test.com");
        user.setPassword("pass");
        user.setEnabled(true);
        userRepository.save(user);

        Patient patient = new Patient();
        patient.setFullName("Пациент Медкарта");
        patient.setBirthDate(LocalDate.of(1980, 3, 3));
        patient.setGender("FEMALE");
        patient.setPhone("+77009876543");
        patient.setAddress("Астана");
        patient.setUser(user);
        return patientRepository.save(patient);
    }

    private Doctor createTestDoctor() {
        User user = new User();
        user.setEmail("meddoctor_" + System.nanoTime() + "@test.com");
        user.setPassword("pass");
        user.setEnabled(true);
        userRepository.save(user);

        Department department = departmentRepository.findAll().stream()
                .findFirst()
                .orElseGet(() -> {
                    Department dep = new Department();
                    dep.setName("Терапия");
                    return departmentRepository.save(dep);
                });

        Doctor doctor = new Doctor();
        doctor.setFullName("Доктор Медкарта");
        doctor.setSpecialization("Терапевт");
        doctor.setUser(user);
        doctor.setDepartment(department);
        return doctorRepository.save(doctor);
    }

    private Appointment createCompletedAppointment(Patient patient, Doctor doctor) {
        ScheduleSlot slot = new ScheduleSlot();
        slot.setDate(TEST_DATE);
        slot.setStartTime(START_TIME);
        slot.setEndTime(END_TIME);
        slot.setDoctor(doctor);
        slot.setBusy(true);
        scheduleSlotRepository.save(slot);

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setSlot(slot);
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment.setComplaints("Жалобы на температуру");
        appointment.setBookedAt(java.time.LocalDateTime.now());
        return appointmentRepository.save(appointment);
    }

    @Test
    void getByPatientTest() {
        Patient patient = createTestPatient();
        List<MedicalRecordResponseDto> records = medicalRecordService.getByPatient(patient.getId());
        assertNotNull(records);
    }

    @Test
    void createMedicalRecordTest() {
        Patient patient = createTestPatient();
        Doctor doctor = createTestDoctor();
        Appointment appointment = createCompletedAppointment(patient, doctor);

        MedicalRecordRequestDto request = MedicalRecordRequestDto.builder()
                .diagnosis(DIAGNOSIS)
                .treatment(TREATMENT)
                .notes(NOTES)
                .build();

        MedicalRecordResponseDto created = medicalRecordService.create(request, appointment.getId(), doctor.getId());

        assertNotNull(created);
        assertNotNull(created.getId());
        assertNotEquals(0L, created.getId());
        assertEquals(DIAGNOSIS, created.getDiagnosis());
        assertEquals(TREATMENT, created.getTreatment());
        assertEquals(NOTES, created.getNotes());

        List<MedicalRecordResponseDto> checkList = medicalRecordService.getByPatient(patient.getId());
        assertTrue(checkList.stream().anyMatch(r -> r.getId().equals(created.getId())));
    }

    @Test
    void updateMedicalRecordTest() {
        Patient patient = createTestPatient();
        Doctor doctor = createTestDoctor();
        Appointment appointment = createCompletedAppointment(patient, doctor);

        MedicalRecordRequestDto createRequest = MedicalRecordRequestDto.builder()
                .diagnosis(DIAGNOSIS)
                .treatment(TREATMENT)
                .notes(NOTES)
                .build();

        MedicalRecordResponseDto created = medicalRecordService.create(createRequest, appointment.getId(), doctor.getId());
        Long recordId = created.getId();

        MedicalRecordRequestDto updateRequest = MedicalRecordRequestDto.builder()
                .diagnosis("ОРВИ")
                .treatment("Антибиотики")
                .notes("Контроль через неделю")
                .build();

        MedicalRecordResponseDto updated = medicalRecordService.update(recordId, updateRequest, doctor.getId());

        assertNotNull(updated);
        assertEquals(recordId, updated.getId());
        assertEquals("ОРВИ", updated.getDiagnosis());
        assertEquals("Антибиотики", updated.getTreatment());

        MedicalRecordResponseDto check = medicalRecordService.getById(recordId);
        assertEquals("ОРВИ", check.getDiagnosis());

        Doctor anotherDoctor = createTestDoctor();
        assertThrows(RuntimeException.class, () ->
                medicalRecordService.update(recordId, updateRequest, anotherDoctor.getId()));
    }

    @Test
    void getByDoctorTest() {
        Patient patient = createTestPatient();
        Doctor doctor = createTestDoctor();
        Appointment appointment = createCompletedAppointment(patient, doctor);

        MedicalRecordRequestDto request = MedicalRecordRequestDto.builder()
                .diagnosis(DIAGNOSIS)
                .treatment(TREATMENT)
                .notes(NOTES)
                .build();

        medicalRecordService.create(request, appointment.getId(), doctor.getId());

        List<MedicalRecordResponseDto> records = medicalRecordService.getByDoctor(doctor.getId());

        assertNotNull(records);
        assertFalse(records.isEmpty());
    }

    @Test
    void getByIdTest() {
        Patient patient = createTestPatient();
        Doctor doctor = createTestDoctor();
        Appointment appointment = createCompletedAppointment(patient, doctor);

        MedicalRecordRequestDto request = MedicalRecordRequestDto.builder()
                .diagnosis(DIAGNOSIS)
                .treatment(TREATMENT)
                .notes(NOTES)
                .build();

        MedicalRecordResponseDto created = medicalRecordService.create(request, appointment.getId(), doctor.getId());
        Long id = created.getId();

        MedicalRecordResponseDto found = medicalRecordService.getById(id);

        assertNotNull(found);
        assertEquals(id, found.getId());
        assertEquals(DIAGNOSIS, found.getDiagnosis());

        assertThrows(RuntimeException.class, () -> medicalRecordService.getById(-1L));
    }

    @Test
    void deleteMedicalRecordTest() {
        Patient patient = createTestPatient();
        Doctor doctor = createTestDoctor();
        Appointment appointment = createCompletedAppointment(patient, doctor);

        MedicalRecordRequestDto request = MedicalRecordRequestDto.builder()
                .diagnosis(DIAGNOSIS)
                .treatment(TREATMENT)
                .notes(NOTES)
                .build();

        MedicalRecordResponseDto created = medicalRecordService.create(request, appointment.getId(), doctor.getId());
        Long id = created.getId();

        medicalRecordService.delete(id, doctor.getId());

        assertThrows(RuntimeException.class, () -> medicalRecordService.getById(id));

        Doctor anotherDoctor = createTestDoctor();
        assertThrows(RuntimeException.class, () -> medicalRecordService.delete(id, anotherDoctor.getId()));
    }
}