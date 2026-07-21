package com.example.application.dto;

import com.example.domain.entity.User;

import java.util.UUID;

public record UserResult(UUID id, String email) {
    public static UserResult from(User user) {
        return new UserResult(user.getId().value(), user.getEmail());
    }
}
