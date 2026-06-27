package com.example.application.dto;

import java.math.BigDecimal;

// Filtros opcionais (null = sem aquele limite) + paginacao.
// page comeca em 0; size e limitado pelo use case (max 50).
public record ListProductsQuery(BigDecimal minPrice, BigDecimal maxPrice, int page, int size) {
}
