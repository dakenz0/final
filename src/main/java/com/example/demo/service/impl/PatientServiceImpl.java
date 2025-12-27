package com.example.demo.service.impl;

import com.example.demo.dto.request.PatientRequestDto;
import com.example.demo.dto.response.PatientResponseDto;
import com.example.demo.entity.Patient;
import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.PatientMapper;
import com.example.demo.repo.PatientRepository;
import com.example.demo.repo.UserRepository;
import com.example.demo.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PatientMapper mapper;

    @Transactional
    @Override
    public PatientResponseDto create(PatientRequestDto request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        if (patientRepository.findByUserEmail(userEmail).isPresent()) {
            throw new BusinessException("У пользователя уже есть профиль пациента");
        }

        Patient patient = mapper.toEntity(request);
        patient.setUser(user);
        Patient saved = patientRepository.save(patient);
        return mapper.toDto(saved);
    }

    @Transactional
    @Override
    public PatientResponseDto update(Long id, PatientRequestDto request, String userEmail) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пациент не найден"));

        if (!patient.getUser().getEmail().equals(userEmail)) {
            throw new BusinessException("Можно редактировать только свой профиль");
        }

        patient.setFullName(request.getFullName());
        patient.setBirthDate(request.getBirthDate());
        patient.setGender(request.getGender());
        patient.setPhone(request.getPhone());
        patient.setAddress(request.getAddress());

        return mapper.toDto(patientRepository.save(patient));
    }

    @Override
    public PatientResponseDto getById(Long id) {
        return patientRepository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Пациент не найден"));
    }

    @Override
    public List<PatientResponseDto> getAll() {
        return mapper.toDtoList(patientRepository.findAll());
    }

    @Override
    public PatientResponseDto getCurrentPatient(String userEmail) {
        return patientRepository.findByUserEmail(userEmail)
                .map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Пациент не найден для пользователя: " + userEmail));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пациент не найден"));
        patientRepository.delete(patient);
    }
}