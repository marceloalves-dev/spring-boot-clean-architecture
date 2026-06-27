package com.example.infrastructure.persistence.repository;

import com.example.application.dto.PageResult;
import com.example.application.port.out.ProductRepository;
import com.example.domain.entity.Product;
import com.example.domain.valueobject.ProductId;
import com.example.infrastructure.persistence.mapper.ProductPersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProductRepositoryImpl implements ProductRepository {

    private final ProductJpaRepository jpa;
    private final ProductPersistenceMapper mapper;

    @Override
    public Optional<Product> findById(ProductId productId) {
        return jpa.findById(productId.value())
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Product> findByName(String name) {
        return jpa.findByName(name)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByNameAndIdNot(String name, ProductId id) {
        return jpa.existsByNameAndIdNot(name, id.value());
    }

    @Override
    public PageResult<Product> findActive(BigDecimal minPrice, BigDecimal maxPrice, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("price").ascending());
        var result = jpa.findActiveInPriceRange(minPrice, maxPrice, pageable);

        var content = result.getContent()
                .stream()
                .map(mapper::toDomain)
                .toList();

        return new PageResult<>(
                content,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Override
    public Product save(Product product) {
        var jpaEntity = mapper.toJpa(product);
        var saved = jpa.save(jpaEntity);
        return mapper.toDomain(saved);
    }
}
