package com.example.dreamscape_1.mapper;

import com.example.dreamscape_1.dto.request.UserRegistrationDto;
import com.example.dreamscape_1.dto.response.UserResponseDto;
import com.example.dreamscape_1.models.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponseDto toResponseDto(User user) {
        if (user == null) {
            return null;
        }

        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setLastLogin(user.getLastLogin());
        dto.setIsActive(user.getIsActive());

        return dto;
    }
}