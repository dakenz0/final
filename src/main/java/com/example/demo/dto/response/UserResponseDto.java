package com.example.demo.dto.response;
import com.example.demo.entity.Role;
import lombok.Data;
import java.util.Set;

@Data
public class UserResponseDto {
    private Long id;
    private String email;
    private Set<Role> roles;
    private boolean enabled;
}
