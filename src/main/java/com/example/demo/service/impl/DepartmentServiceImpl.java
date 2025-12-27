package com.example.demo.service.impl;

import com.example.demo.dto.request.DepartmentRequestDto;
import com.example.demo.dto.response.DepartmentResponseDto;
import com.example.demo.entity.Department;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.DepartmentMapper;
import com.example.demo.repo.DepartmentRepository;
import com.example.demo.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository repository;
    private final DepartmentMapper mapper;

    @Transactional
    @Override
    public DepartmentResponseDto create(DepartmentRequestDto request) {
        Department entity = mapper.toEntity(request);
        Department saved = repository.save(entity);
        return mapper.toDto(saved);
    }

    @Transactional
    @Override
    public DepartmentResponseDto update(Long id, DepartmentRequestDto request) {
        Department entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Отделение не найдено: " + id));

        entity.setName(request.getName());
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public DepartmentResponseDto getById(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Отделение не найдено: " + id));
    }

    @Override
    public List<DepartmentResponseDto> getAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Transactional
    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Отделение не найдено: " + id);
        }
        repository.deleteById(id);
    }
}