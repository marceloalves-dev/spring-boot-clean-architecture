package com.example.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateProductRequest(
        @NotBlank(message = "name is required") String name,
        @NotNull(message = "price is required")
        @Positive(message = "price must be positive")BigDecimal price
        ) {}
