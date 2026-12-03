package com.smartcars.controller.api;

import com.smartcars.dto.request.UserLoginRequestDTO;
import com.smartcars.dto.response.UserResponseDTO;
import com.smartcars.security.JwtService;
import com.smartcars.service.UsersService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

@Controller
@RequestMapping("/api/users")
public class UsersLoginController {

    private final UsersService userService;
    private final JwtService jwtService;

    @Value("${app.security.cookie-secure:false}")
    private boolean secureCookie;

    public UsersLoginController(
            UsersService userService,
            JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody UserLoginRequestDTO request,
            HttpServletResponse response) {

        UserResponseDTO user = userService.login(request);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password"));
        }

        String token = jwtService.generateToken(user.email());

        ResponseCookie accessTokenCookie = ResponseCookie
                .from("ACCESS_TOKEN", token)
                .httpOnly(true)
                .secure(secureCookie)
                .path("/")
                .maxAge(Duration.ofMinutes(15))
                .sameSite("Lax")
                .build();

        response.addHeader(
                "Set-Cookie",
                accessTokenCookie.toString()
        );

        return ResponseEntity.ok(
                Map.of(
                        "message", "Login successful",
                        "user", user
                )
        );
    }
}
