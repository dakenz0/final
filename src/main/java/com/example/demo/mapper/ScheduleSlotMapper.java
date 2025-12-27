package com.example.demo.mapper;

import com.example.demo.dto.request.ScheduleSlotRequestDto;
import com.example.demo.dto.response.ScheduleSlotResponseDto;
import com.example.demo.entity.ScheduleSlot;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ScheduleSlotMapper {

    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "busy", constant = "false")
    ScheduleSlot toEntity(ScheduleSlotRequestDto request);

    @Mapping(target = "doctorId", source = "doctor.id")
    @Mapping(target = "doctorFullName", source = "doctor.fullName")
    ScheduleSlotResponseDto toDto(ScheduleSlot slot);

    List<ScheduleSlotResponseDto> toDtoList(List<ScheduleSlot> slots);
}

