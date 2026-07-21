package com.example.application.port.in;

import com.example.application.dto.AuthResult;
import com.example.application.dto.AuthenticateUserCommand;

public interface AuthenticateUserUseCase {

    AuthResult execute(AuthenticateUserCommand command);
}
