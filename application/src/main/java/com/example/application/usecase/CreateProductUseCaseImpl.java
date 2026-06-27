package com.example.application.usecase;

import com.example.application.dto.CreateProductCommand;
import com.example.application.dto.ProductResult;
import com.example.application.exception.DuplicateResourceException;
import com.example.application.port.in.CreateProductUseCase;
import com.example.application.port.out.ProductRepository;
import com.example.domain.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional
public class CreateProductUseCaseImpl implements CreateProductUseCase {

    private final ProductRepository repository;

    @Override
    public ProductResult execute(CreateProductCommand command) {
        var existing = repository.findByName(command.name());

        if (existing.isPresent()) {
            var product = existing.get();
            if (product.isActive()) {
                // ja existe um produto ATIVO com esse nome -> duplicado de verdade
                throw new DuplicateResourceException("Product already exists: " + command.name());
            }
            // existe mas estava deletado (soft delete) -> revive: reativa e atualiza o preco
            product.activate();
            product.changePrice(command.price());
            return ProductResult.from(repository.save(product));
        }

        var product = Product.create(command.name(), command.price());
        return ProductResult.from(repository.save(product));
    }
}
