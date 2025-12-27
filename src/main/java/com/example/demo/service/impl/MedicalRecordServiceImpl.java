package com.example.demo.service.impl;

import com.example.demo.dto.request.MedicalRecordRequestDto;
import com.example.demo.dto.response.MedicalRecordResponseDto;
import com.example.demo.entity.*;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.MedicalRecordMapper;
import com.example.demo.repo.AppointmentRepository;
import com.example.demo.repo.MedicalRecordRepository;
import com.example.demo.service.MedicalRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MedicalRecordServiceImpl implements MedicalRecordService {

    private final MedicalRecordRepository repository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordMapper mapper;

    @Transactional
    @Override
    public MedicalRecordResponseDto create(MedicalRecordRequestDto request, Long appointmentId, Long doctorId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Приём не найден"));

        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new BusinessException("Карта создаётся только после завершения приёма");
        }

        if (!appointment.getSlot().getDoctor().getId().equals(doctorId)) {
            throw new BusinessException("Только лечащий врач может создать карту");
        }

        MedicalRecord record = mapper.toEntity(request);
        record.setPatient(appointment.getPatient());
        record.setDoctor(appointment.getSlot().getDoctor());
        record.setAppointment(appointment);

        return mapper.toDto(repository.save(record));
    }

    @Transactional
    @Override
    public MedicalRecordResponseDto update(Long id, MedicalRecordRequestDto request, Long doctorId) {
        MedicalRecord record = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена"));

        if (!record.getDoctor().getId().equals(doctorId)) {
            throw new BusinessException("Редактировать может только лечащий врач");
        }

        record.setDiagnosis(request.getDiagnosis());
        record.setTreatment(request.getTreatment());
        record.setNotes(request.getNotes());

        return mapper.toDto(repository.save(record));
    }

    @Override
    public List<MedicalRecordResponseDto> getByPatient(Long patientId) {
        return mapper.toDtoList(repository.findByPatientId(patientId));
    }

    @Override
    public List<MedicalRecordResponseDto> getByDoctor(Long doctorId) {
        return mapper.toDtoList(repository.findByDoctorId(doctorId));
    }

    @Override
    public MedicalRecordResponseDto getById(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена"));
    }

    @Transactional
    @Override
    public void delete(Long id, Long doctorId) {
        MedicalRecord record = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена"));

        if (!record.getDoctor().getId().equals(doctorId)) {
            throw new BusinessException("Удалить может только лечащий врач");
        }

        repository.delete(record);
    }
}