package com.example.api.mapper;

import com.example.api.dto.CreateProductRequest;
import com.example.api.dto.PagedProductResponse;
import com.example.api.dto.ProductResponse;
import com.example.api.dto.UpdateProductRequest;
import com.example.application.dto.CreateProductCommand;
import com.example.application.dto.PageResult;
import com.example.application.dto.ProductResult;
import com.example.application.dto.UpdateProductCommand;
import com.example.domain.valueobject.Money;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ProductHttpMapper {

    public CreateProductCommand toCommand(CreateProductRequest createProductRequest){
        return new CreateProductCommand(createProductRequest.name(), new Money(createProductRequest.price()));
    }

    public UpdateProductCommand toCommand(UUID id, UpdateProductRequest updateProductRequest){
        return new UpdateProductCommand(id, updateProductRequest.name(), new Money(updateProductRequest.price()));
    }

    public ProductResponse toResponse(ProductResult productResult){
        return new ProductResponse(
                productResult.id(),
                productResult.name(),
                productResult.price(),
                productResult.active()
        );
    }

    public PagedProductResponse toPagedResponse(PageResult<ProductResult> page){
        var content = page.content()
                .stream()
                .map(this::toResponse)
                .toList();

        return new PagedProductResponse(
                content,
                page.page(),
                page.size(),
                page.totalElements(),
                page.totalPages()
        );
    }
}
