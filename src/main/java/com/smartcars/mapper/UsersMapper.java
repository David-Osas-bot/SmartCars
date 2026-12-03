package com.smartcars.mapper;

import com.smartcars.dto.response.UserResponseDTO;
import com.smartcars.entity.Users;

public class UsersMapper {

    public static UserResponseDTO toResponse(Users user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .build();
    }
}
