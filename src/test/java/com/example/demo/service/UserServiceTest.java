package com.example.demo.service;

import com.example.demo.dto.request.ChangePasswordRequestDto;
import com.example.demo.dto.request.UserCreateRequestDto;

import com.example.demo.dto.response.UserResponseDto;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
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
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    private static final String TEST_EMAIL = "usertest_" + System.nanoTime() + "@test.com";
    private static final String TEST_PASSWORD = "password123";
    private static final String NEW_PASSWORD = "newpassword456";

    private User createTestUser(Role role) {
        UserCreateRequestDto request = UserCreateRequestDto.builder()
                .email(TEST_EMAIL)
                .password(TEST_PASSWORD)
                .role(role)
                .build();

        userService.createByAdmin(request);
        return userRepository.findByEmail(TEST_EMAIL).get();
    }

    @Test
    void getAllTest() {
        List<UserResponseDto> users = userService.getAll();
        assertNotNull(users);
    }

    @Test
    void createByAdminTest() {
        UserCreateRequestDto request = UserCreateRequestDto.builder()
                .email(TEST_EMAIL)
                .password(TEST_PASSWORD)
                .role(Role.PATIENT)
                .build();

        UserResponseDto created = userService.createByAdmin(request);

        assertNotNull(created);
        assertNotNull(created.getId());
        assertNotEquals(0L, created.getId());
        assertEquals(TEST_EMAIL, created.getEmail());
        assertTrue(created.isEnabled());
        assertTrue(created.getRoles().contains(Role.PATIENT));

        UserResponseDto check = userService.getByEmail(TEST_EMAIL);
        assertEquals(created.getId(), check.getId());
    }


    @Test
    @Order(4)
    void toggleEnabledTest() {
        User user = createTestUser(Role.PATIENT);

        UserResponseDto disabled = userService.toggleEnabled(user.getId());
        assertFalse(disabled.isEnabled());

        UserResponseDto enabled = userService.toggleEnabled(user.getId());
        assertTrue(enabled.isEnabled());
    }

    @Test
    void changePasswordTest() {
        User user = createTestUser(Role.PATIENT);

        ChangePasswordRequestDto request = ChangePasswordRequestDto.builder()
                .oldPassword(TEST_PASSWORD)
                .newPassword(NEW_PASSWORD)
                .build();

        userService.changePassword(TEST_EMAIL, request);

        User updatedUser = userRepository.findByEmail(TEST_EMAIL).get();
        assertTrue(userRepository.findByEmail(TEST_EMAIL).isPresent());
    }

    @Test
    void deleteTest() {
        User user = createTestUser(Role.PATIENT);

        userService.delete(user.getId());

        assertFalse(userRepository.existsById(user.getId()));
        assertThrows(RuntimeException.class, () -> userService.getByEmail(TEST_EMAIL));
    }
}