package com.example.demo.mapper;

import com.example.demo.dto.response.UserResponseDto;
import com.example.demo.entity.User;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponseDto toDto(User user);
    List<UserResponseDto> toDtoList(List<User> users);
}

