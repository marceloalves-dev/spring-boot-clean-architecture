package com.example.application.dto;

import java.math.BigDecimal;

public record ListProductsQuery(BigDecimal minPrice, BigDecimal maxPrice, int page, int size) {
}
