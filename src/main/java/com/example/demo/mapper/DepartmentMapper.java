package com.example.demo.mapper;

import com.example.demo.dto.request.DepartmentRequestDto;
import com.example.demo.dto.response.DepartmentResponseDto;
import com.example.demo.entity.Department;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {
    Department toEntity(DepartmentRequestDto request);
    DepartmentResponseDto toDto(Department department);
    List<DepartmentResponseDto> toDtoList(List<Department> departments);
}

