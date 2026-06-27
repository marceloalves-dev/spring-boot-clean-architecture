package com.example.api.dto;

import java.util.List;

public record PagedProductResponse(
        List<ProductResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {}
