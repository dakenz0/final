package com.example.demo.dto.request;

public record LoginRequestDto(
        String email,
        String password
) {
    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
