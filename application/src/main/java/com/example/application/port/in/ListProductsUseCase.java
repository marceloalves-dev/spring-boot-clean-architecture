package com.example.application.port.in;

import com.example.application.dto.ListProductsQuery;
import com.example.application.dto.PageResult;
import com.example.application.dto.ProductResult;

public interface ListProductsUseCase {
    PageResult<ProductResult> execute(ListProductsQuery query);
}
