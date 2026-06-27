package com.example.application.dto;

import com.example.domain.valueobject.Money;

import java.util.UUID;

public record UpdateProductCommand(UUID id, String name, Money price) {
}
