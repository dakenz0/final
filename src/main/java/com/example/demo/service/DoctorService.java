package com.example.demo.service;

import com.example.demo.dto.request.DoctorRequestDto;
import com.example.demo.dto.response.DoctorResponseDto;

import java.util.List;

public interface DoctorService {

    DoctorResponseDto create(DoctorRequestDto request, String userEmail);

    DoctorResponseDto update(Long id, DoctorRequestDto request);

    DoctorResponseDto getById(Long id);

    List<DoctorResponseDto> getAll();

    DoctorResponseDto getCurrentDoctor(String userEmail);

    void delete(Long id);
}

