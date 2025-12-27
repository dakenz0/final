package com.example.demo.service;

import com.example.demo.dto.request.ChangePasswordRequestDto;
import com.example.demo.dto.request.UserCreateRequestDto;
import com.example.demo.dto.request.UserProfileRequestDto;
import com.example.demo.dto.response.UserResponseDto;
import com.example.demo.entity.Role;

import java.util.List;

public interface UserService {


    UserResponseDto createByAdmin(UserCreateRequestDto request);

    List<UserResponseDto> getAll();

    UserResponseDto assignRole(Long id, Role role);

    UserResponseDto toggleEnabled(Long id);

    void delete(Long id);

    UserResponseDto updateProfile(String email, UserProfileRequestDto request);

    void changePassword(String email, ChangePasswordRequestDto request);

    UserResponseDto getByEmail(String email);
}