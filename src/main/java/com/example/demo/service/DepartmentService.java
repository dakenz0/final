package com.example.demo.service;

import com.example.demo.dto.request.DepartmentRequestDto;
import com.example.demo.dto.response.DepartmentResponseDto;

import java.util.List;

public interface DepartmentService {
    DepartmentResponseDto create(DepartmentRequestDto request);
    DepartmentResponseDto update(Long id, DepartmentRequestDto request);
    DepartmentResponseDto getById(Long id);
    List<DepartmentResponseDto> getAll();
    void delete(Long id);
}

