package com.example.application.dto;

public record AuthResult(String token, long expiresIn) {
}
