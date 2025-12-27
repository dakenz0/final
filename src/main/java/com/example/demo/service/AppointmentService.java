package com.example.demo.service;

import com.example.demo.dto.request.AppointmentRequestDto;
import com.example.demo.dto.response.AppointmentResponseDto;

import java.util.List;

public interface AppointmentService {

    AppointmentResponseDto book(AppointmentRequestDto request, Long patientId);

    AppointmentResponseDto cancel(Long id, Long patientId);

    AppointmentResponseDto complete(Long id, Long doctorId);

    List<AppointmentResponseDto> getByPatient(Long patientId);

    List<AppointmentResponseDto> getByDoctor(Long doctorId);

    void delete(Long id); // ADMIN
}

