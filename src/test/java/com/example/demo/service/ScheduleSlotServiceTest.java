package com.example.demo.service;

import com.example.demo.dto.request.ScheduleSlotRequestDto;
import com.example.demo.dto.response.ScheduleSlotResponseDto;
import com.example.demo.entity.Department;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.User;
import com.example.demo.repo.DepartmentRepository;
import com.example.demo.repo.DoctorRepository;
import com.example.demo.repo.ScheduleSlotRepository;
import com.example.demo.repo.UserRepository;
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
class ScheduleSlotServiceTest {

    @Autowired
    private ScheduleSlotService scheduleSlotService;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ScheduleSlotRepository scheduleSlotRepository;

    private static final LocalDate TEST_DATE = LocalDate.of(2026, 1, 15);
    private static final LocalTime START_TIME = LocalTime.of(10, 0);
    private static final LocalTime END_TIME = LocalTime.of(11, 0);
    private static final LocalTime UPDATED_START = LocalTime.of(14, 0);
    private static final LocalTime UPDATED_END = LocalTime.of(15, 0);

    private String generateUniqueEmail() {
        return "slotdoctor_" + System.nanoTime() + "@test.com";
    }

    private Doctor createTestDoctor() {
        User user = new User();
        user.setEmail(generateUniqueEmail());
        user.setPassword("encodedPass");
        user.setEnabled(true);
        userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setFullName("Доктор Тестовый");
        doctor.setSpecialization("Терапевт");
        doctor.setUser(user);

        Department department = departmentRepository.findAll().stream()
                .findFirst()
                .orElseGet(() -> {
                    Department dep = new Department();
                    dep.setName("Тестовое отделение");
                    return departmentRepository.save(dep);
                });

        doctor.setDepartment(department);

        return doctorRepository.save(doctor);
    }

    @Test
    void getAllByDoctorTest() {
        Doctor doctor = createTestDoctor();

        List<ScheduleSlotResponseDto> slots = scheduleSlotService.getAllByDoctor(doctor.getId());

        assertNotNull(slots);
    }

    @Test
    void createSlotTest() {
        Doctor doctor = createTestDoctor();

        ScheduleSlotRequestDto request = ScheduleSlotRequestDto.builder()
                .date(TEST_DATE)
                .startTime(START_TIME)
                .endTime(END_TIME)
                .build();

        ScheduleSlotResponseDto created = scheduleSlotService.create(request, doctor.getId());

        assertNotNull(created);
        assertNotNull(created.getId());
        assertNotEquals(0L, created.getId());
        assertEquals(TEST_DATE, created.getDate());
        assertEquals(START_TIME, created.getStartTime());
        assertEquals(END_TIME, created.getEndTime());
        assertFalse(created.isBusy());

        List<ScheduleSlotResponseDto> checkList = scheduleSlotService.getAllByDoctor(doctor.getId());
        assertTrue(checkList.stream().anyMatch(s -> s.getId().equals(created.getId())));
    }

    @Test
    void updateSlotTest() {
        Doctor doctor = createTestDoctor();

        ScheduleSlotRequestDto createRequest = ScheduleSlotRequestDto.builder()
                .date(TEST_DATE)
                .startTime(START_TIME)
                .endTime(END_TIME)
                .build();

        ScheduleSlotResponseDto created = scheduleSlotService.create(createRequest, doctor.getId());
        Long slotId = created.getId();

        ScheduleSlotRequestDto updateRequest = ScheduleSlotRequestDto.builder()
                .date(TEST_DATE)
                .startTime(UPDATED_START)
                .endTime(UPDATED_END)
                .build();

        ScheduleSlotResponseDto updated = scheduleSlotService.update(slotId, updateRequest, doctor.getId());

        assertNotNull(updated);
        assertEquals(slotId, updated.getId());
        assertEquals(UPDATED_START, updated.getStartTime());
        assertEquals(UPDATED_END, updated.getEndTime());

        ScheduleSlotResponseDto check = scheduleSlotService.getAllByDoctor(doctor.getId())
                .stream()
                .filter(s -> s.getId().equals(slotId))
                .findFirst()
                .orElse(null);

        assertNotNull(check);
        assertEquals(UPDATED_START, check.getStartTime());
        assertEquals(UPDATED_END, check.getEndTime());

        Doctor anotherDoctor = createTestDoctor();
        assertThrows(RuntimeException.class, () ->
                scheduleSlotService.update(slotId, updateRequest, anotherDoctor.getId()));

        assertThrows(RuntimeException.class, () ->
                scheduleSlotService.update(-1L, updateRequest, doctor.getId()));
    }

    @Test
    void getFreeSlotsTest() {
        Doctor doctor = createTestDoctor();

        ScheduleSlotRequestDto request = ScheduleSlotRequestDto.builder()
                .date(TEST_DATE)
                .startTime(START_TIME)
                .endTime(END_TIME)
                .build();

        scheduleSlotService.create(request, doctor.getId());

        List<ScheduleSlotResponseDto> freeSlots = scheduleSlotService.getFreeSlots(doctor.getId(), TEST_DATE);

        assertNotNull(freeSlots);
        assertFalse(freeSlots.isEmpty());
        assertTrue(freeSlots.stream().allMatch(s -> !s.isBusy()));
    }

    @Test
    void deleteSlotTest() {
        Doctor doctor = createTestDoctor();

        ScheduleSlotRequestDto request = ScheduleSlotRequestDto.builder()
                .date(TEST_DATE)
                .startTime(START_TIME)
                .endTime(END_TIME)
                .build();

        ScheduleSlotResponseDto created = scheduleSlotService.create(request, doctor.getId());
        Long slotId = created.getId();

        scheduleSlotService.delete(slotId, doctor.getId());

        List<ScheduleSlotResponseDto> remaining = scheduleSlotService.getAllByDoctor(doctor.getId());
        assertTrue(remaining.stream().noneMatch(s -> s.getId().equals(slotId)));

        Doctor anotherDoctor = createTestDoctor();
        ScheduleSlotRequestDto anotherRequest = ScheduleSlotRequestDto.builder()
                .date(TEST_DATE.plusDays(1))
                .startTime(START_TIME)
                .endTime(END_TIME)
                .build();

        ScheduleSlotResponseDto anotherSlot = scheduleSlotService.create(anotherRequest, anotherDoctor.getId());

        assertThrows(RuntimeException.class, () ->
                scheduleSlotService.delete(anotherSlot.getId(), doctor.getId()));

        assertThrows(RuntimeException.class, () ->
                scheduleSlotService.delete(-1L, doctor.getId()));
    }
}