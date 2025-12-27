package com.example.demo.service;

import com.example.demo.dto.request.PatientRequestDto;
import com.example.demo.dto.response.PatientResponseDto;
import com.example.demo.entity.User;
import com.example.demo.repo.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PatientServiceTest {

    @Autowired
    private PatientService patientService;

    @Autowired
    private UserRepository userRepository;

    private static final String USER_EMAIL = "patient@test.com";
    private static final String FULL_NAME = "Иванов Иван Иванович";
    private static final String UPDATED_NAME = "Петров Пётр Петрович";

    private User createTestUser() {
        User user = new User();
        user.setEmail(USER_EMAIL);
        user.setPassword("encodedPassword");
        user.setEnabled(true);
        return userRepository.save(user);
    }

    @Test
    void getAllPatientsTest() {
        List<PatientResponseDto> patients = patientService.getAll();

        assertNotNull(patients);
        for (PatientResponseDto dto : patients) {
            assertNotNull(dto);
            assertNotNull(dto.getId());
            assertNotNull(dto.getFullName());
        }
    }

    @Test
    void createPatientTest() {
        User user = createTestUser();

        PatientRequestDto request = PatientRequestDto.builder()
                .fullName(FULL_NAME)
                .birthDate(LocalDate.of(1990, 5, 15))
                .gender("MALE")
                .phone("+77001234567")
                .address("Алматы, ул. Абая 10")
                .build();

        PatientResponseDto created = patientService.create(request, USER_EMAIL);

        assertNotNull(created);
        assertNotNull(created.getId());
        assertNotEquals(0L, created.getId());
        assertEquals(FULL_NAME, created.getFullName());

        PatientResponseDto check = patientService.getCurrentPatient(USER_EMAIL);
        assertNotNull(check);
        assertEquals(created.getId(), check.getId());
        assertEquals(FULL_NAME, check.getFullName());

        assertThrows(RuntimeException.class, () -> patientService.create(request, USER_EMAIL));
    }

    @Test
    void updatePatientTest() {
        User user = createTestUser();
        PatientRequestDto createRequest = PatientRequestDto.builder()
                .fullName(FULL_NAME)
                .birthDate(LocalDate.of(1990, 5, 15))
                .gender("MALE")
                .phone("+77001234567")
                .address("Алматы")
                .build();
        PatientResponseDto created = patientService.create(createRequest, USER_EMAIL);

        Long patientId = created.getId();

        PatientRequestDto updateRequest = PatientRequestDto.builder()
                .fullName(UPDATED_NAME)
                .birthDate(LocalDate.of(1985, 10, 10))
                .gender("MALE")
                .phone("+77009876543")
                .address("Астана")
                .build();

        PatientResponseDto updated = patientService.update(patientId, updateRequest, USER_EMAIL);

        assertNotNull(updated);
        assertEquals(patientId, updated.getId());
        assertEquals(UPDATED_NAME, updated.getFullName());

        PatientResponseDto check = patientService.getById(patientId);
        assertEquals(UPDATED_NAME, check.getFullName());

        assertThrows(RuntimeException.class, () -> patientService.update(-1L, updateRequest, USER_EMAIL));
    }

    @Test
    void getCurrentPatientTest() {
        User user = createTestUser();
        PatientRequestDto request = PatientRequestDto.builder()
                .fullName(FULL_NAME)
                .birthDate(LocalDate.of(1990, 5, 15))
                .gender("MALE")
                .phone("+77001234567")
                .address("Алматы")
                .build();

        patientService.create(request, USER_EMAIL);

        PatientResponseDto current = patientService.getCurrentPatient(USER_EMAIL);

        assertNotNull(current);
        assertEquals(FULL_NAME, current.getFullName());

        assertThrows(RuntimeException.class, () -> patientService.getCurrentPatient("nonexistent@example.com"));
    }

    @Test
    void deletePatientTest() {
        User user = createTestUser();
        PatientRequestDto request = PatientRequestDto.builder()
                .fullName(FULL_NAME)
                .birthDate(LocalDate.of(1990, 5, 15))
                .gender("MALE")
                .phone("+77001234567")
                .address("Алматы")
                .build();

        PatientResponseDto created = patientService.create(request, USER_EMAIL);
        Long id = created.getId();

        patientService.delete(id);

        assertThrows(RuntimeException.class, () -> patientService.getById(id));

        assertThrows(RuntimeException.class, () -> patientService.delete(-1L));
    }
}