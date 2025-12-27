package com.example.demo.dto.response;
import lombok.Data;

@Data
public class DoctorResponseDto {
    private Long id;
    private String fullName;
    private String email;
    private String specialization;
    private String departmentName;
}
