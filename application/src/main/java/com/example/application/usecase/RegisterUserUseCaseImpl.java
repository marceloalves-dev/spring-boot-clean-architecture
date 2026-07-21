package com.example.application.usecase;

import com.example.application.dto.RegisterUserCommand;
import com.example.application.dto.UserResult;
import com.example.application.exception.DuplicateResourceException;
import com.example.application.port.in.RegisterUserUseCase;
import com.example.application.port.out.PasswordHasher;
import com.example.application.port.out.UserRepository;
import com.example.domain.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Component
@RequiredArgsConstructor
@Transactional
public class RegisterUserUseCaseImpl implements RegisterUserUseCase {
    private final UserRepository repository;
    private final PasswordHasher passwordHasher;

    @Override
    public UserResult execute(RegisterUserCommand command) {
        var email = command.email() == null ? null : command.email().trim().toLowerCase(Locale.ROOT);

        if (email != null && repository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already registered: " + email);
        }

        var passwordHash = passwordHasher.hash(command.rawPassword());
        var user = User.register(email, passwordHash);

        return UserResult.from(repository.save(user));
    }
}
