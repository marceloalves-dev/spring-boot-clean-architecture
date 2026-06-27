package com.example.application.usecase;

import com.example.application.exception.ResourceNotFoundException;
import com.example.application.port.in.DeleteProductUseCase;
import com.example.application.port.out.ProductRepository;
import com.example.domain.valueobject.ProductId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
public class DeleteProductUseCaseImpl implements DeleteProductUseCase {

    private final ProductRepository repository;

    @Override
    public void execute(UUID id) {
        var product = repository.findById(new ProductId(id))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));

        product.deactivate();
        repository.save(product);
    }
}
