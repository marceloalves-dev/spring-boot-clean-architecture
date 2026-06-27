package com.example.application.dto;

import com.example.domain.entity.Product;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResult(UUID id, String name, BigDecimal price, boolean active) {

    public static ProductResult from(Product product){
        return new ProductResult(
                product.getId().value(),
                product.getName(),
                product.getPrice().amount(),
                product.isActive()
        );
    }

}
