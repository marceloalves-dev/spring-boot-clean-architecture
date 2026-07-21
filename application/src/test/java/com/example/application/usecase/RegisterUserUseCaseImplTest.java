package com.example.application.usecase;

import com.example.application.dto.RegisterUserCommand;
import com.example.application.exception.DuplicateResourceException;
import com.example.application.port.out.PasswordHasher;
import com.example.application.port.out.UserRepository;
import com.example.domain.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("RegisterUserUseCaseImpl")
class RegisterUserUseCaseImplTest {
    @Mock
    UserRepository repository;

    @Mock
    PasswordHasher passwordHasher;

    @InjectMocks
    RegisterUserUseCaseImpl useCase;

    @Test
    @DisplayName("normalizes the email, hashes the password and persists the user")
    void registersUser_whenCommandIsValid() {
        given(repository.existsByEmail("user@example.com")).willReturn(false);
        given(passwordHasher.hash("strongpass123")).willReturn("password-hash");
        given(repository.save(any(User.class))).willAnswer(invocation -> invocation.getArgument(0));

        var result = useCase.execute(new RegisterUserCommand("  User@Example.COM  ", "strongpass123"));

        var userCaptor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getEmail()).isEqualTo("user@example.com");
        assertThat(userCaptor.getValue().getPasswordHash()).isEqualTo("password-hash");
        assertThat(result.id()).isNotNull();
        assertThat(result.email()).isEqualTo("user@example.com");
    }

    @Test
    @DisplayName("rejects a duplicate email without hashing or persisting")
    void rejectsDuplicateEmail() {
        given(repository.existsByEmail("user@example.com")).willReturn(true);

        assertThatThrownBy(() -> useCase.execute(
                new RegisterUserCommand("User@Example.COM", "strongpass123")
        ))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Email already registered: user@example.com");

        verify(passwordHasher, never()).hash(any());
        verify(repository, never()).save(any());
    }
}
