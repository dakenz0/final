package com.example.demo.mapper;

import com.example.demo.dto.request.AppointmentRequestDto;
import com.example.demo.dto.response.AppointmentResponseDto;
import com.example.demo.entity.Appointment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AppointmentMapper {

    @Mapping(target = "slot", ignore = true)
    @Mapping(target = "patient", ignore = true)
    @Mapping(target = "bookedAt", ignore = true)
    @Mapping(target = "status", constant = "BOOKED")
    Appointment toEntity(AppointmentRequestDto request);

    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "patientFullName", source = "patient.fullName")
    @Mapping(target = "doctorId", source = "slot.doctor.id")
    @Mapping(target = "doctorFullName", source = "slot.doctor.fullName")
    @Mapping(target = "specialization", source = "slot.doctor.specialization")
    @Mapping(target = "departmentName", source = "slot.doctor.department.name")
    @Mapping(target = "date", source = "slot.date")
    @Mapping(target = "startTime", source = "slot.startTime")
    @Mapping(target = "endTime", source = "slot.endTime")
    AppointmentResponseDto toDto(Appointment appointment);

    List<AppointmentResponseDto> toDtoList(List<Appointment> appointments);
}


