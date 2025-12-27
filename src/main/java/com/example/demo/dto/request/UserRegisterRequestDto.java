package com.example.demo.dto.request;
import lombok.Data;

@Data
public class UserRegisterRequestDto {
    private String email;
    private String password;
    private String role;
}
