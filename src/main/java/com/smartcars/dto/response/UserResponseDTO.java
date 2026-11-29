package com.smartcars.dto.response;

import lombok.Builder;

@Builder
public record UserResponseDTO(
        String firstName,
        String lastName,
        String email,
        String phone
) {}