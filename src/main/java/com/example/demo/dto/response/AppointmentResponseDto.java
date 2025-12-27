package com.example.demo.dto.response;
import com.example.demo.entity.AppointmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class AppointmentResponseDto {
    private Long id;

    private Long patientId;
    private String patientFullName;

    private Long doctorId;
    private String doctorFullName;
    private String specialization;
    private String departmentName;

    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    private LocalDateTime bookedAt;
    private AppointmentStatus status;
    private String complaints;
}


