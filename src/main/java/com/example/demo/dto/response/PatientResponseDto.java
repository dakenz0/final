package com.example.demo.dto.response;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientResponseDto {
    private Long id;
    private String fullName;
    private String email;
    private LocalDate birthDate;
    private String gender;
    private String phone;
    private String address;
}


