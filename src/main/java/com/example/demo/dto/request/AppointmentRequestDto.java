package com.example.demo.dto.request;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AppointmentRequestDto {
    private Long slotId;
    private String complaints;

}


