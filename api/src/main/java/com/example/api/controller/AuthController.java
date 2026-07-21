package com.example.api.controller;

import com.example.api.dto.AuthResponse;
import com.example.api.dto.LoginRequest;
import com.example.api.dto.RegisterRequest;
import com.example.api.dto.UserResponse;
import com.example.api.mapper.AuthHttpMapper;
import com.example.application.port.in.AuthenticateUserUseCase;
import com.example.application.port.in.RegisterUserUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "User registration and login (JWT)")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final AuthenticateUserUseCase authenticateUserUseCase;
    private final AuthHttpMapper mapper;

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a user account. Returns 409 if the email is already registered.")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        var result = registerUserUseCase.execute(mapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(result));
    }

    @PostMapping("/login")
    @Operation(summary = "Log in", description = "Validates credentials and returns a JWT access token. Returns 401 if invalid.")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        var result = authenticateUserUseCase.execute(mapper.toCommand(request));
        return ResponseEntity.ok(mapper.toResponse(result));
    }
}
