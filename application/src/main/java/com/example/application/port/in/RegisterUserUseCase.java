package com.example.application.port.in;

import com.example.application.dto.RegisterUserCommand;
import com.example.application.dto.UserResult;

public interface RegisterUserUseCase {

    UserResult execute(RegisterUserCommand command);
}
