package com.example.application.port.in;

import com.example.application.dto.CreateProductCommand;
import com.example.application.dto.ProductResult;

public interface CreateProductUseCase {
    ProductResult execute(CreateProductCommand command);
}
