package com.example.demo.controller;

import com.example.demo.dto.request.DepartmentRequestDto;
import com.example.demo.dto.response.DepartmentResponseDto;
import com.example.demo.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/departments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DepartmentController {

    private final DepartmentService departmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponseDto create(@RequestBody DepartmentRequestDto request) {
        return departmentService.create(request);
    }

    @PutMapping("/{id}")
    public DepartmentResponseDto update(@PathVariable Long id, @RequestBody DepartmentRequestDto request) {
        return departmentService.update(id, request);
    }

    @GetMapping("/{id}")
    public DepartmentResponseDto getById(@PathVariable Long id) {
        return departmentService.getById(id);
    }

    @GetMapping
    public List<DepartmentResponseDto> getAll() {
        return departmentService.getAll();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        departmentService.delete(id);
    }
}