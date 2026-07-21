package com.example.application.usecase;

import com.example.application.dto.AuthResult;
import com.example.application.dto.AuthenticateUserCommand;
import com.example.application.exception.InvalidCredentialsException;
import com.example.application.port.in.AuthenticateUserUseCase;
import com.example.application.port.out.PasswordHasher;
import com.example.application.port.out.TokenProvider;
import com.example.application.port.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthenticateUserUseCaseImpl implements AuthenticateUserUseCase {
    private final UserRepository repository;
    private final PasswordHasher passwordHasher;
    private final TokenProvider tokenProvider;

    @Override
    public AuthResult execute(AuthenticateUserCommand command) {
        var email = command.email() == null ? null : command.email().trim().toLowerCase(Locale.ROOT);

        var user = repository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordHasher.matches(command.rawPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        return tokenProvider.generate(user);
    }
}
