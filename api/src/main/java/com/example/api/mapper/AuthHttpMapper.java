package com.example.api.mapper;

import com.example.api.dto.AuthResponse;
import com.example.api.dto.LoginRequest;
import com.example.api.dto.RegisterRequest;
import com.example.api.dto.UserResponse;
import com.example.application.dto.AuthResult;
import com.example.application.dto.AuthenticateUserCommand;
import com.example.application.dto.RegisterUserCommand;
import com.example.application.dto.UserResult;
import org.springframework.stereotype.Component;

@Component
public class AuthHttpMapper {

    public RegisterUserCommand toCommand(RegisterRequest request) {
        return new RegisterUserCommand(request.email(), request.password());
    }

    public AuthenticateUserCommand toCommand(LoginRequest request) {
        return new AuthenticateUserCommand(request.email(), request.password());
    }

    public UserResponse toResponse(UserResult result) {
        return new UserResponse(result.id(), result.email());
    }

    public AuthResponse toResponse(AuthResult result) {
        return new AuthResponse(result.token(), "Bearer", result.expiresIn());
    }
}
