package com.example.demo.dto.request;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class ScheduleSlotRequestDto {
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
}


