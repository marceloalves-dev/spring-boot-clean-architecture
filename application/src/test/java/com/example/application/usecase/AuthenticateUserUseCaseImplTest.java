package com.example.application.usecase;

import com.example.application.dto.AuthResult;
import com.example.application.dto.AuthenticateUserCommand;
import com.example.application.exception.InvalidCredentialsException;
import com.example.application.port.out.PasswordHasher;
import com.example.application.port.out.TokenProvider;
import com.example.application.port.out.UserRepository;
import com.example.domain.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthenticateUserUseCaseImpl")
class AuthenticateUserUseCaseImplTest {
    @Mock
    UserRepository repository;

    @Mock
    PasswordHasher passwordHasher;

    @Mock
    TokenProvider tokenProvider;

    @InjectMocks
    AuthenticateUserUseCaseImpl useCase;

    @Test
    @DisplayName("normalizes credentials and returns a token when they are valid")
    void authenticatesUser_whenCredentialsAreValid() {
        var user = User.register("user@example.com", "password-hash");
        var expected = new AuthResult("signed-token", 3600);
        given(repository.findByEmail("user@example.com")).willReturn(Optional.of(user));
        given(passwordHasher.matches("strongpass123", "password-hash")).willReturn(true);
        given(tokenProvider.generate(user)).willReturn(expected);

        var result = useCase.execute(new AuthenticateUserCommand(
                "  User@Example.COM  ",
                "strongpass123"
        ));

        assertThat(result).isEqualTo(expected);
        verify(tokenProvider).generate(user);
    }

    @Test
    @DisplayName("returns the same generic error when the email does not exist")
    void rejectsUnknownEmail() {
        given(repository.findByEmail("missing@example.com")).willReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(
                new AuthenticateUserCommand("missing@example.com", "strongpass123")
        ))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");

        verify(passwordHasher, never()).matches(any(), any());
        verify(tokenProvider, never()).generate(any());
    }

    @Test
    @DisplayName("returns a generic error and does not issue a token when the password is wrong")
    void rejectsWrongPassword() {
        var user = User.register("user@example.com", "password-hash");
        given(repository.findByEmail("user@example.com")).willReturn(Optional.of(user));
        given(passwordHasher.matches("wrong-password", "password-hash")).willReturn(false);

        assertThatThrownBy(() -> useCase.execute(
                new AuthenticateUserCommand("user@example.com", "wrong-password")
        ))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");

        verify(tokenProvider, never()).generate(any());
    }
}
