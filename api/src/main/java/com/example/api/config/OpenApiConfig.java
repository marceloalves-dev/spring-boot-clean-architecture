package com.example.api.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Product API — Clean Architecture",
                version = "v1",
                description = """
                        REST API for product management built with Spring Boot and \
                        Clean / Hexagonal Architecture (4 Maven modules). Features soft delete + revive, \
                        paginated price filtering, JWT authentication, Bean Validation and RFC-7807 error responses. \
                        Get a token via POST /api/v1/auth/login, then click Authorize and paste it.""",
                contact = @Contact(name = "Marcelo Alves")
        )
)

@SecurityScheme(
        name = "bearer-jwt",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}
