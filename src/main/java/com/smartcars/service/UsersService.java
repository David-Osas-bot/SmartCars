package com.smartcars.service;

import com.smartcars.dto.request.UserRequestDTO;
import com.smartcars.entity.Users;
import com.smartcars.repository.UsersRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsersService {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;

    public UsersService(
            UsersRepository usersRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register a new user
    public Users registerUser(UserRequestDTO request) {

//        if (!request.password().equals(request.confirmPassword())) {
//            throw new IllegalArgumentException("Passwords do not match");
//        }

        if (usersRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        Users user = Users.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .enabled(true)
                .build();

        return usersRepository.save(user);
    }

    // Get all users
    @Transactional(readOnly = true)
    public List<Users> getAllUsers() {
        return usersRepository.findAll();
    }

    // Get user by ID
    @Transactional(readOnly = true)
    public Users getUserById(Long id) {
        return usersRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Get user by email
    @Transactional(readOnly = true)
    public Users getUserByEmail(String email) {
        return usersRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Check if email exists
    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return usersRepository.existsByEmail(email);
    }
}