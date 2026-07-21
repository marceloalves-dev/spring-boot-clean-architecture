package com.example.domain.entity;

import com.example.domain.exception.DomainException;
import com.example.domain.valueobject.UserId;

public class User {
    private final UserId id;
    private final String email;
    private final String passwordHash;

    private User(UserId id, String email, String passwordHash) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public static User register(String email, String passwordHash) {
        if (email == null || email.isBlank()) {
            throw new DomainException("Email is required");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new DomainException("Password hash is required");
        }
        return new User(UserId.generate(), email, passwordHash);
    }

    public static User reconstitute(UserId id, String email, String passwordHash) {
        return new User(id, email, passwordHash);
    }

    public UserId getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
