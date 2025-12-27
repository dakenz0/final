package com.example.demo.mapper;

import com.example.demo.dto.request.PatientRequestDto;
import com.example.demo.dto.response.PatientResponseDto;
import com.example.demo.entity.Patient;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PatientMapper {

    Patient toEntity(PatientRequestDto request);

    @Mapping(target = "email", source = "user.email")
    PatientResponseDto toDto(Patient patient);

    List<PatientResponseDto> toDtoList(List<Patient> patients);
}

