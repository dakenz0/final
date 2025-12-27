package com.example.demo.service;

import com.example.demo.dto.request.DoctorRequestDto;
import com.example.demo.dto.response.DoctorResponseDto;
import com.example.demo.entity.Department;
import com.example.demo.entity.User;
import com.example.demo.repo.DepartmentRepository;
import com.example.demo.repo.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DoctorServiceTest {
    @Autowired
    private DoctorService doctorService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DepartmentRepository departmentRepository;


    private static final String DOCTOR_EMAIL = "doctor@test.com";
    private static final String FULL_NAME = "Сидоров Сидор Сидорович";
    private static final String SPECIALIZATION = "Хирург";
    private static final String UPDATED_NAME = "Кузнецов Кузьма Кузьмич";

    private User createTestUser() {
        User user = new User();
        user.setEmail(DOCTOR_EMAIL);
        user.setPassword("encodedPass");
        user.setEnabled(true);
        return userRepository.save(user);
    }

    private Department createTestDepartment() {
        Department department = new Department();
        department.setName("Хирургия");
        return departmentRepository.save(department);
    }

    @Test
    void getAllDoctorsTest() {
        List<DoctorResponseDto> doctors = doctorService.getAll();

        assertNotNull(doctors);

        for (DoctorResponseDto dto : doctors) {
            assertNotNull(dto);
            assertNotNull(dto.getId());
            assertNotNull(dto.getFullName());
            assertNotNull(dto.getSpecialization());
        }
    }

    @Test
    void createDoctorTest() {
        User user = createTestUser();
        Department department = createTestDepartment();

        DoctorRequestDto request = DoctorRequestDto.builder()
                .fullName(FULL_NAME)
                .specialization(SPECIALIZATION)
                .departmentId(department.getId())
                .build();

        DoctorResponseDto created = doctorService.create(request, DOCTOR_EMAIL);

        assertNotNull(created);
        assertNotNull(created.getId());
        assertNotEquals(0L, created.getId());
        assertEquals(FULL_NAME, created.getFullName());
        assertEquals(SPECIALIZATION, created.getSpecialization());

        DoctorResponseDto check = doctorService.getCurrentDoctor(DOCTOR_EMAIL);
        assertNotNull(check);
        assertEquals(created.getId(), check.getId());
        assertEquals(FULL_NAME, check.getFullName());
    }

    @Test
    @Order(3)
    @DisplayName("Проверяем функционал обновления профиля врача")
    void updateDoctorTest() {
        User user = createTestUser();
        Department department = createTestDepartment();

        DoctorRequestDto createRequest = DoctorRequestDto.builder()
                .fullName(FULL_NAME)
                .specialization(SPECIALIZATION)
                .departmentId(department.getId())
                .build();

        DoctorResponseDto created = doctorService.create(createRequest, DOCTOR_EMAIL);
        Long doctorId = created.getId();

        DoctorRequestDto updateRequest = DoctorRequestDto.builder()
                .fullName(UPDATED_NAME)
                .specialization("Терапевт")
                .departmentId(department.getId())
                .build();

        DoctorResponseDto updated = doctorService.update(doctorId, updateRequest);

        assertNotNull(updated);
        assertEquals(doctorId, updated.getId());
        assertEquals(UPDATED_NAME, updated.getFullName());
        assertEquals("Терапевт", updated.getSpecialization());

        DoctorResponseDto check = doctorService.getById(doctorId);
        assertEquals(UPDATED_NAME, check.getFullName());
        assertThrows(RuntimeException.class, () -> doctorService.update(-1L, updateRequest));
    }

    @Test
    void getDoctorByIdTest() {
        User user = createTestUser();
        Department department = createTestDepartment();

        DoctorRequestDto request = DoctorRequestDto.builder()
                .fullName(FULL_NAME)
                .specialization(SPECIALIZATION)
                .departmentId(department.getId())
                .build();

        DoctorResponseDto created = doctorService.create(request, DOCTOR_EMAIL);
        Long id = created.getId();

        DoctorResponseDto found = doctorService.getById(id);

        assertNotNull(found);
        assertEquals(id, found.getId());
        assertEquals(FULL_NAME, found.getFullName());

        assertThrows(RuntimeException.class, () -> doctorService.getById(-1L));
    }

    @Test
    void getCurrentDoctorTest() {
        User user = createTestUser();
        Department department = createTestDepartment();

        DoctorRequestDto request = DoctorRequestDto.builder()
                .fullName(FULL_NAME)
                .specialization(SPECIALIZATION)
                .departmentId(department.getId())
                .build();

        doctorService.create(request, DOCTOR_EMAIL);

        DoctorResponseDto current = doctorService.getCurrentDoctor(DOCTOR_EMAIL);

        assertNotNull(current);
        assertEquals(FULL_NAME, current.getFullName());


        assertThrows(RuntimeException.class, () -> doctorService.getCurrentDoctor("unknown@test.com"));
    }

    @Test
    void deleteDoctorTest() {
        User user = createTestUser();
        Department department = createTestDepartment();

        DoctorRequestDto request = DoctorRequestDto.builder()
                .fullName(FULL_NAME)
                .specialization(SPECIALIZATION)
                .departmentId(department.getId())
                .build();

        DoctorResponseDto created = doctorService.create(request, DOCTOR_EMAIL);
        Long id = created.getId();

        doctorService.delete(id);
        assertThrows(RuntimeException.class, () -> doctorService.getById(id));
        assertThrows(RuntimeException.class, () -> doctorService.delete(-1L));
    }
}