package com.example.application.dto;

public record AuthenticateUserCommand(String email, String rawPassword) {
}
