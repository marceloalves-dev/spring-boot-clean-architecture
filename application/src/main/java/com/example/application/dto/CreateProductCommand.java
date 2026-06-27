package com.example.application.dto;

import com.example.domain.valueobject.Money;

public record CreateProductCommand(String name, Money price) {
}
