package com.smartcars.service;

import com.smartcars.dto.request.UserLoginRequestDTO;
import com.smartcars.dto.request.UserRequestDTO;
import com.smartcars.dto.request.UserUpdateRequestDTO;
import com.smartcars.dto.response.UserResponseDTO;
import com.smartcars.entity.Users;
import com.smartcars.mapper.UsersMapper;
import com.smartcars.repository.UsersRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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

    // CREATE
    public Users registerUser(UserRequestDTO request) {

        if (!request.password().equals(request.confirmPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Passwords do not match"
            );
        }

        String email = request.email().trim().toLowerCase();

        if (usersRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        Users user = Users.builder()
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone().trim())
                .enabled(true)
                .build();

        return usersRepository.save(user);
    }

    // READ ALL
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {
        return usersRepository.findAll()
                .stream()
                .map(UsersMapper::toResponse)
                .toList();
    }

    // READ ONE
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long id) {
        return UsersMapper.toResponse(findUserById(id));
    }

    // UPDATE
    public UserResponseDTO updateUser(
            Long id,
            UserUpdateRequestDTO request
    ) {
        Users user = findUserById(id);

        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setPhone(request.phone().trim());

        return UsersMapper.toResponse(usersRepository.save(user));
    }

    // DELETE
    public void deleteUser(Long id) {
        Users user = findUserById(id);
        usersRepository.delete(user);
    }

    // LOGIN - retained from your existing implementation
    public UserResponseDTO login(UserLoginRequestDTO request) {

        Users user = usersRepository.findByEmail(
                request.getEmail().trim().toLowerCase()
        ).orElse(null);

        if (user == null || !Boolean.TRUE.equals(user.getEnabled())) {
            return null;
        }

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        )) {
            return null;
        }

        return UsersMapper.toResponse(user);
    }

    // INTERNAL USER LOOKUP
    private Users findUserById(Long id) {
        return usersRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }
}
