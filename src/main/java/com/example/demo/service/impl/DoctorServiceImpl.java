package com.example.demo.service.impl;

import com.example.demo.dto.request.DoctorRequestDto;
import com.example.demo.dto.response.DoctorResponseDto;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.DoctorMapper;
import com.example.demo.repo.DepartmentRepository;
import com.example.demo.repo.DoctorRepository;
import com.example.demo.repo.UserRepository;
import com.example.demo.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final DoctorMapper mapper;

    @Transactional
    @Override
    public DoctorResponseDto create(DoctorRequestDto request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        Doctor doctor = mapper.toEntity(request);
        doctor.setUser(user);
        Doctor saved = doctorRepository.save(doctor);
        return mapper.toDto(saved);
    }

    @Transactional
    @Override
    public DoctorResponseDto update(Long id, DoctorRequestDto request) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Врач не найден"));

        doctor.setFullName(request.getFullName());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setDepartment(departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Отделение не найдено")));

        Doctor updated = doctorRepository.save(doctor);
        return mapper.toDto(updated);
    }

    @Override
    public DoctorResponseDto getById(Long id) {
        return doctorRepository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Врач не найден"));
    }

    @Override
    public List<DoctorResponseDto> getAll() {
        return mapper.toDtoList(doctorRepository.findAll());
    }

    @Override
    public DoctorResponseDto getCurrentDoctor(String userEmail) {
        return doctorRepository.findByUserEmail(userEmail)
                .map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Врач не найден для пользователя: " + userEmail));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Врач не найден"));

        doctorRepository.delete(doctor);
    }
}