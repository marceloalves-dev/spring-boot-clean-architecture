package com.example.application.port.in;

import com.example.application.dto.FindProductQuery;
import com.example.application.dto.ProductResult;

public interface FindProductUseCase {
    ProductResult execute(FindProductQuery query);
}
