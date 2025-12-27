package com.example.demo.service.impl;

import com.example.demo.dto.request.DepartmentRequestDto;
import com.example.demo.dto.response.DepartmentResponseDto;
import com.example.demo.entity.Department;
import com.example.demo.repo.DepartmentRepository;
import com.example.demo.service.DepartmentService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DepartmentServiceIntegrationTest {

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private DepartmentRepository departmentRepository;

    private static final String TEST_NAME = "Кардиология";
    private static final String UPDATED_NAME = "Неврология";

    @Test
    void getAll_shouldReturnNonEmptyList() {
        List<DepartmentResponseDto> departments = departmentService.getAll();

        assertThat(departments)
                .isNotNull();
    }

    @Test
    void create_shouldCreateDepartment() {
        DepartmentRequestDto request = DepartmentRequestDto.builder()
                .name(TEST_NAME)
                .build();

        DepartmentResponseDto created = departmentService.create(request);

        assertThat(created)
                .isNotNull()
                .extracting(DepartmentResponseDto::getId).isNotNull();
        assertThat(created.getName()).isEqualTo(TEST_NAME);

        assertThat(departmentRepository.findById(created.getId()))
                .isPresent()
                .get()
                .extracting(Department::getName)
                .isEqualTo(TEST_NAME);
    }

    @Test
    void update_shouldUpdateDepartment() {
        DepartmentRequestDto createRequest = DepartmentRequestDto.builder().name(TEST_NAME).build();
        DepartmentResponseDto created = departmentService.create(createRequest);
        DepartmentRequestDto updateRequest = DepartmentRequestDto.builder().name(UPDATED_NAME).build();
        DepartmentResponseDto updated = departmentService.update(created.getId(), updateRequest);

        assertThat(updated.getName()).isEqualTo(UPDATED_NAME);
        assertThat(updated.getId()).isEqualTo(created.getId());

        assertThat(departmentRepository.findById(created.getId()))
                .get()
                .extracting(Department::getName)
                .isEqualTo(UPDATED_NAME);
    }

    @Test
    void delete_shouldRemoveDepartment() {
        DepartmentRequestDto request = DepartmentRequestDto.builder().name(TEST_NAME).build();
        DepartmentResponseDto created = departmentService.create(request);
        departmentService.delete(created.getId());
        assertThat(departmentRepository.findById(created.getId()))
                .isEmpty();
    }
}