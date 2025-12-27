package com.example.demo.mapper;

import com.example.demo.dto.request.DoctorRequestDto;
import com.example.demo.dto.response.DoctorResponseDto;
import com.example.demo.entity.Doctor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DoctorMapper {

    @Mapping(target = "department.id", source = "departmentId")
    Doctor toEntity(DoctorRequestDto request);

    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "departmentName", source = "department.name")
    DoctorResponseDto toDto(Doctor doctor);

    List<DoctorResponseDto> toDtoList(List<Doctor> doctors);
}

