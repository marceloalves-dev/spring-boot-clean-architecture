package com.example.api.controller;

import com.example.api.dto.CreateProductRequest;
import com.example.api.dto.PagedProductResponse;
import com.example.api.dto.ProductResponse;
import com.example.api.dto.UpdateProductRequest;
import com.example.api.mapper.ProductHttpMapper;
import com.example.application.dto.FindProductQuery;
import com.example.application.dto.ListProductsQuery;
import com.example.application.port.in.CreateProductUseCase;
import com.example.application.port.in.DeleteProductUseCase;
import com.example.application.port.in.FindProductUseCase;
import com.example.application.port.in.ListProductsUseCase;
import com.example.application.port.in.UpdateProductUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final FindProductUseCase findProductUseCase;
    private final ListProductsUseCase listProductsUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final ProductHttpMapper mapper;

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request){
        var result = createProductUseCase.execute(mapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(result));
    }

    @GetMapping
    public ResponseEntity<PagedProductResponse> list(
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size){
        var result = listProductsUseCase.execute(new ListProductsQuery(minPrice, maxPrice, page, size));
        return ResponseEntity.ok(mapper.toPagedResponse(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findById(@PathVariable UUID id){
        var result = findProductUseCase.execute(new FindProductQuery(id));
        return ResponseEntity.ok(mapper.toResponse(result));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(@PathVariable UUID id,
                                                  @Valid @RequestBody UpdateProductRequest request){
        var result = updateProductUseCase.execute(mapper.toCommand(id, request));
        return ResponseEntity.ok(mapper.toResponse(result));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id){
        deleteProductUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
