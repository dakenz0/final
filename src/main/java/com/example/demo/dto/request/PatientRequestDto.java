package com.example.demo.dto.request;

import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientRequestDto {
    private String fullName;
    private LocalDate birthDate;
    private String gender;
    private String phone;
    private String address;
}
