package com.example.demo.service;

import com.example.demo.dto.request.PatientRequestDto;
import com.example.demo.dto.response.PatientResponseDto;

import java.util.List;

public interface PatientService {
    PatientResponseDto create(PatientRequestDto request, String userEmail);
    PatientResponseDto update(Long id, PatientRequestDto request, String userEmail);
    PatientResponseDto getById(Long id);
    List<PatientResponseDto> getAll();
    PatientResponseDto getCurrentPatient(String userEmail);
    void delete(Long id);
}