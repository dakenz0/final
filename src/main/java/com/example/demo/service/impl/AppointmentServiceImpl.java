package com.example.demo.service.impl;

import com.example.demo.dto.request.AppointmentRequestDto;
import com.example.demo.dto.response.AppointmentResponseDto;
import com.example.demo.entity.*;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.AppointmentMapper;
import com.example.demo.repo.AppointmentRepository;
import com.example.demo.repo.PatientRepository;     // ← Добавлен импорт
import com.example.demo.repo.ScheduleSlotRepository;
import com.example.demo.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ScheduleSlotRepository slotRepository;
    private final PatientRepository patientRepository;     // ← Добавлено поле
    private final AppointmentMapper mapper;

    @Transactional
    @Override
    public AppointmentResponseDto book(AppointmentRequestDto request, Long patientId) {
        ScheduleSlot slot = slotRepository.findById(request.getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("Слот не найден"));

        if (slot.isBusy()) {
            throw new BusinessException("Слот уже занят");
        }

        if (slot.getDate().isBefore(LocalDate.now())) {
            throw new BusinessException("Нельзя записаться на прошедшую дату");
        }
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Пациент не найден"));

        Appointment appointment = mapper.toEntity(request);
        appointment.setPatient(patient);
        appointment.setSlot(slot);
        appointment.setBookedAt(LocalDateTime.now());
        appointment.setStatus(AppointmentStatus.BOOKED);

        slot.setBusy(true);
        slotRepository.save(slot);

        Appointment saved = appointmentRepository.save(appointment);
        return mapper.toDto(saved);
    }

    @Transactional
    @Override
    public AppointmentResponseDto cancel(Long id, Long patientId) {
        Appointment appointment = getAppointmentOrThrow(id);

        if (!appointment.getPatient().getId().equals(patientId)) {
            throw new BusinessException("Можно отменить только свою запись");
        }

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new BusinessException("Запись уже обработана");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.getSlot().setBusy(false);
        slotRepository.save(appointment.getSlot());

        return mapper.toDto(appointment);
    }

    @Transactional
    @Override
    public AppointmentResponseDto complete(Long id, Long doctorId) {
        Appointment appointment = getAppointmentOrThrow(id);

        if (!appointment.getSlot().getDoctor().getId().equals(doctorId)) {
            throw new BusinessException("Можно завершить только свой приём");
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        return mapper.toDto(appointment);
    }

    @Override
    public List<AppointmentResponseDto> getByPatient(Long patientId) {
        return mapper.toDtoList(appointmentRepository.findByPatientId(patientId));
    }

    @Override
    public List<AppointmentResponseDto> getByDoctor(Long doctorId) {
        return mapper.toDtoList(appointmentRepository.findBySlotDoctorId(doctorId));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        Appointment appointment = getAppointmentOrThrow(id);

        if (appointment.getStatus() == AppointmentStatus.BOOKED) {
            appointment.getSlot().setBusy(false);
            slotRepository.save(appointment.getSlot());
        }

        appointmentRepository.delete(appointment);
    }

    private Appointment getAppointmentOrThrow(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Запись не найдена"));
    }
}