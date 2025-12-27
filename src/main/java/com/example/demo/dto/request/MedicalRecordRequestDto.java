package com.example.demo.dto.request;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MedicalRecordRequestDto {

    private String diagnosis;
    private String treatment;
    private String notes;
}
