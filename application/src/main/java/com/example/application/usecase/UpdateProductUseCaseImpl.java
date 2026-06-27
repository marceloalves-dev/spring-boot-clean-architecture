package com.example.application.usecase;

import com.example.application.dto.ProductResult;
import com.example.application.dto.UpdateProductCommand;
import com.example.application.exception.DuplicateResourceException;
import com.example.application.exception.ResourceNotFoundException;
import com.example.application.port.in.UpdateProductUseCase;
import com.example.application.port.out.ProductRepository;
import com.example.domain.valueobject.ProductId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional
public class UpdateProductUseCaseImpl implements UpdateProductUseCase {

    private final ProductRepository repository;

    @Override
    public ProductResult execute(UpdateProductCommand command) {
        var productId = new ProductId(command.id());

        var product = repository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + command.id()));

        if (repository.existsByNameAndIdNot(command.name(), productId)) {
            throw new DuplicateResourceException("Product already exists: " + command.name());
        }

        product.rename(command.name());
        product.changePrice(command.price());

        return ProductResult.from(repository.save(product));
    }
}
