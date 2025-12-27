package com.example.demo.mapper;

import com.example.demo.dto.request.MedicalRecordRequestDto;
import com.example.demo.dto.response.MedicalRecordResponseDto;
import com.example.demo.entity.MedicalRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MedicalRecordMapper {

    @Mapping(target = "patient", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "appointment", ignore = true)
    @Mapping(target = "visitDate", expression = "java(java.time.LocalDate.now())")
    MedicalRecord toEntity(MedicalRecordRequestDto request);

    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "patientFullName", source = "patient.fullName")
    @Mapping(target = "doctorId", source = "doctor.id")
    @Mapping(target = "doctorFullName", source = "doctor.fullName")
    @Mapping(target = "appointmentId", source = "appointment.id")
    MedicalRecordResponseDto toDto(MedicalRecord record);

    List<MedicalRecordResponseDto> toDtoList(List<MedicalRecord> records);
}


