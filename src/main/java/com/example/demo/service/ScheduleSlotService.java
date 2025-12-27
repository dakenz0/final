package com.example.demo.service;

import com.example.demo.dto.request.ScheduleSlotRequestDto;
import com.example.demo.dto.response.ScheduleSlotResponseDto;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleSlotService {
    ScheduleSlotResponseDto create(ScheduleSlotRequestDto request, Long doctorId);
    ScheduleSlotResponseDto update(Long id, ScheduleSlotRequestDto request, Long doctorId);
    List<ScheduleSlotResponseDto> getFreeSlots(Long doctorId, LocalDate date);
    List<ScheduleSlotResponseDto> getAllByDoctor(Long doctorId);
    void delete(Long id, Long doctorId);
}

