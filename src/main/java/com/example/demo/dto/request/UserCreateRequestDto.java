package com.example.demo.dto.request;

import com.example.demo.entity.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserCreateRequestDto {
    private String email;
    private String password;
    private Role role;
}
