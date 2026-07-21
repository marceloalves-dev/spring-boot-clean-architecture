package com.example.application.dto;

public record RegisterUserCommand(String email, String rawPassword) {
}
