package com.example.application.usecase;

import com.example.application.dto.FindProductQuery;
import com.example.application.dto.ProductResult;
import com.example.application.exception.ResourceNotFoundException;
import com.example.application.port.in.FindProductUseCase;
import com.example.application.port.out.ProductRepository;
import com.example.domain.valueobject.ProductId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FindProductUseCaseImpl implements FindProductUseCase {

    private final ProductRepository repository;

    @Override
    public ProductResult execute(FindProductQuery query) {
        return repository.findById(new ProductId(query.id()))
                .map(ProductResult::from)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + query.id()));
    }
}
