package com.example.demo.service.impl;

import com.example.demo.dto.request.ScheduleSlotRequestDto;
import com.example.demo.dto.response.ScheduleSlotResponseDto;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.ScheduleSlot;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.ScheduleSlotMapper;
import com.example.demo.repo.DoctorRepository;
import com.example.demo.repo.ScheduleSlotRepository;
import com.example.demo.service.ScheduleSlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ScheduleSlotServiceImpl implements ScheduleSlotService {

    private final ScheduleSlotRepository repository;
    private final DoctorRepository doctorRepository;
    private final ScheduleSlotMapper mapper;

    @Transactional
    @Override
    public ScheduleSlotResponseDto create(ScheduleSlotRequestDto request, Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Врач не найден"));

        validateTime(request);

        ScheduleSlot slot = mapper.toEntity(request);
        slot.setDoctor(doctor);
        return mapper.toDto(repository.save(slot));
    }

    @Transactional
    @Override
    public ScheduleSlotResponseDto update(Long id, ScheduleSlotRequestDto request, Long doctorId) {
        ScheduleSlot slot = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Слот не найден"));

        if (!slot.getDoctor().getId().equals(doctorId)) {
            throw new BusinessException("Можно редактировать только свои слоты");
        }

        if (slot.isBusy()) {
            throw new BusinessException("Нельзя редактировать занятый слот");
        }

        validateTime(request);

        slot.setDate(request.getDate());
        slot.setStartTime(request.getStartTime());
        slot.setEndTime(request.getEndTime());

        return mapper.toDto(repository.save(slot));
    }

    @Override
    public List<ScheduleSlotResponseDto> getFreeSlots(Long doctorId, LocalDate date) {
        return mapper.toDtoList(repository.findFreeByDoctorAndDate(doctorId, date));
    }

    @Override
    public List<ScheduleSlotResponseDto> getAllByDoctor(Long doctorId) {
        return mapper.toDtoList(repository.findByDoctorId(doctorId));
    }

    @Transactional
    @Override
    public void delete(Long id, Long doctorId) {
        ScheduleSlot slot = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Слот не найден"));

        if (!slot.getDoctor().getId().equals(doctorId)) {
            throw new BusinessException("Можно удалять только свои слоты");
        }

        if (slot.isBusy()) {
            throw new BusinessException("Нельзя удалить занятый слот");
        }

        repository.delete(slot);
    }

    private void validateTime(ScheduleSlotRequestDto request) {
        if (request.getStartTime().isAfter(request.getEndTime()) || request.getStartTime().equals(request.getEndTime())) {
            throw new BusinessException("Неверный временной интервал");
        }
    }
}