package com.example.demo.service;

import com.example.demo.dto.request.AppointmentRequestDto;
import com.example.demo.dto.response.AppointmentResponseDto;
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
class AppointmentServiceTest {

    @Autowired
    private AppointmentService appointmentService;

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

    private static final LocalDate TEST_DATE = LocalDate.of(2026, 1, 20);
    private static final LocalTime START_TIME = LocalTime.of(9, 0);
    private static final LocalTime END_TIME = LocalTime.of(10, 0);
    private static final String COMPLAINTS = "Болит голова";

    private Patient createTestPatient() {
        User user = new User();
        user.setEmail("patient_" + System.nanoTime() + "@test.com");
        user.setPassword("pass");
        user.setEnabled(true);
        userRepository.save(user);

        Patient patient = new Patient();
        patient.setFullName("Пациент Тестовый");
        patient.setBirthDate(LocalDate.of(1990, 1, 1));
        patient.setGender("MALE");
        patient.setPhone("+77001234567");
        patient.setAddress("Алматы");
        patient.setUser(user);
        return patientRepository.save(patient);
    }

    private Doctor createTestDoctor() {
        User user = new User();
        user.setEmail("doctor_" + System.nanoTime() + "@test.com");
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
        doctor.setFullName("Доктор Тестовый");
        doctor.setSpecialization("Терапевт");
        doctor.setUser(user);
        doctor.setDepartment(department);
        return doctorRepository.save(doctor);
    }

    private ScheduleSlot createFreeSlot(Doctor doctor) {
        ScheduleSlot slot = new ScheduleSlot();
        slot.setDate(TEST_DATE);
        slot.setStartTime(START_TIME);
        slot.setEndTime(END_TIME);
        slot.setDoctor(doctor);
        slot.setBusy(false);
        return scheduleSlotRepository.save(slot);
    }

    @Test
    void getByPatientTest() {
        Patient patient = createTestPatient();
        List<AppointmentResponseDto> appointments = appointmentService.getByPatient(patient.getId());
        assertNotNull(appointments);
    }

    @Test
    void bookAppointmentTest() {
        Patient patient = createTestPatient();
        Doctor doctor = createTestDoctor();
        ScheduleSlot slot = createFreeSlot(doctor);

        AppointmentRequestDto request = AppointmentRequestDto.builder()
                .slotId(slot.getId())
                .complaints(COMPLAINTS)
                .build();

        AppointmentResponseDto booked = appointmentService.book(request, patient.getId());

        assertNotNull(booked);
        assertNotNull(booked.getId());
        assertNotEquals(0L, booked.getId());
        assertEquals(AppointmentStatus.BOOKED, booked.getStatus());
        assertEquals(COMPLAINTS, booked.getComplaints());

        ScheduleSlot updatedSlot = scheduleSlotRepository.findById(slot.getId()).get();
        assertTrue(updatedSlot.isBusy());

        List<AppointmentResponseDto> checkList = appointmentService.getByPatient(patient.getId());
        assertTrue(checkList.stream().anyMatch(a -> a.getId().equals(booked.getId())));
    }

    @Test
    void cancelAppointmentTest() {
        Patient patient = createTestPatient();
        Doctor doctor = createTestDoctor();
        ScheduleSlot slot = createFreeSlot(doctor);

        AppointmentRequestDto request = AppointmentRequestDto.builder()
                .slotId(slot.getId())
                .complaints(COMPLAINTS)
                .build();

        AppointmentResponseDto booked = appointmentService.book(request, patient.getId());
        Long appointmentId = booked.getId();

        AppointmentResponseDto cancelled = appointmentService.cancel(appointmentId, patient.getId());

        assertNotNull(cancelled);
        assertEquals(AppointmentStatus.CANCELLED, cancelled.getStatus());

        ScheduleSlot updatedSlot = scheduleSlotRepository.findById(slot.getId()).get();
        assertFalse(updatedSlot.isBusy());

        assertThrows(RuntimeException.class, () -> appointmentService.cancel(appointmentId, patient.getId()));
    }


    @Test
    void getByDoctorTest() {
        Patient patient = createTestPatient();
        Doctor doctor = createTestDoctor();
        ScheduleSlot slot = createFreeSlot(doctor);

        AppointmentRequestDto request = AppointmentRequestDto.builder()
                .slotId(slot.getId())
                .complaints(COMPLAINTS)
                .build();

        appointmentService.book(request, patient.getId());

        List<AppointmentResponseDto> appointments = appointmentService.getByDoctor(doctor.getId());

        assertNotNull(appointments);
        assertFalse(appointments.isEmpty());
    }

    @Test
    void deleteAppointmentTest() {
        Patient patient = createTestPatient();
        Doctor doctor = createTestDoctor();
        ScheduleSlot slot = createFreeSlot(doctor);

        AppointmentRequestDto request = AppointmentRequestDto.builder()
                .slotId(slot.getId())
                .complaints(COMPLAINTS)
                .build();

        AppointmentResponseDto booked = appointmentService.book(request, patient.getId());
        Long appointmentId = booked.getId();

        appointmentService.delete(appointmentId);

        List<AppointmentResponseDto> remaining = appointmentService.getByPatient(patient.getId());
        assertTrue(remaining.stream().noneMatch(a -> a.getId().equals(appointmentId)));

        assertThrows(RuntimeException.class, () -> appointmentService.delete(-1L));
    }
}