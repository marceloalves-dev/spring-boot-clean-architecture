package com.example.application.port.in;

import com.example.application.dto.ProductResult;
import com.example.application.dto.UpdateProductCommand;

public interface UpdateProductUseCase {
    ProductResult execute(UpdateProductCommand command);
}
