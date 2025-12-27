package com.example.demo.dto.response;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ScheduleSlotResponseDto {
    private Long id;
    private Long doctorId;
    private String doctorFullName;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean busy;
}


