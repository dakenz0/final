package com.example.demo.service;

import com.example.demo.dto.request.MedicalRecordRequestDto;
import com.example.demo.dto.response.MedicalRecordResponseDto;

import java.util.List;

public interface MedicalRecordService {

    MedicalRecordResponseDto create(MedicalRecordRequestDto request, Long appointmentId, Long doctorId);

    MedicalRecordResponseDto update(Long id, MedicalRecordRequestDto request, Long doctorId);

    List<MedicalRecordResponseDto> getByPatient(Long patientId);

    List<MedicalRecordResponseDto> getByDoctor(Long doctorId);

    MedicalRecordResponseDto getById(Long id);

    void delete(Long id, Long doctorId);
}

