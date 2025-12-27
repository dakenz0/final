package com.example.demo.dto.response;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class MedicalRecordResponseDto {
    private Long id;

    private Long patientId;
    private String patientFullName;

    private Long doctorId;
    private String doctorFullName;

    private Long appointmentId;
    private LocalDate visitDate;

    private String diagnosis;
    private String treatment;
    private String notes;
}


