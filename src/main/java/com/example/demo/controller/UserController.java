package com.example.demo.controller;

import com.example.demo.dto.request.*;
import com.example.demo.dto.request.UserCreateRequestDto;
import com.example.demo.dto.response.UserResponseDto;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    @PutMapping("/me/profile")
    public UserResponseDto updateMyProfile(@RequestBody UserProfileRequestDto request,
                                           @AuthenticationPrincipal String userEmail) {
        return userService.updateProfile(userEmail, request);
    }

    @PatchMapping("/me/password")
    public void changePassword(@RequestBody ChangePasswordRequestDto request,
                               @AuthenticationPrincipal String userEmail) {
        userService.changePassword(userEmail, request);
    }

    @GetMapping("/me")
    public UserResponseDto getCurrent(@AuthenticationPrincipal String userEmail) {
        return userService.getByEmail(userEmail);
    }

    @PostMapping("/admin/create")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponseDto createByAdmin(@RequestBody UserCreateRequestDto request) {
        return userService.createByAdmin(request);
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponseDto> getAllUsers() {
        return userService.getAll();
    }

    @PatchMapping("/admin/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponseDto assignRole(@PathVariable Long id, @RequestBody RoleAssignRequestDto request) {
        return userService.assignRole(id, request.getRole());
    }

    @PatchMapping("/admin/{id}/toggle-enabled")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponseDto toggleEnabled(@PathVariable Long id) {
        return userService.toggleEnabled(id);
    }

    // Удаление пользователя
    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.delete(id);
    }
}