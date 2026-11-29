package com.smartcars.controller;

import com.smartcars.dto.request.UserRequestDTO;
import com.smartcars.dto.response.UserResponseDTO;
import com.smartcars.mapper.UsersMapper;
import com.smartcars.service.UsersService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UsersController {

    private final UsersService usersService;

    public UsersController(UsersService usersService) {
        this.usersService = usersService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> registerUser(
            @Valid @RequestBody UserRequestDTO request
    ) {
        UserResponseDTO response = UsersMapper.toResponse(
                usersService.registerUser(request)
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}