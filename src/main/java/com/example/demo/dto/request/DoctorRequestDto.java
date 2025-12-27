package com.example.demo.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DoctorRequestDto {
    private String fullName;
    private String specialization;
    private Long departmentId;
}
