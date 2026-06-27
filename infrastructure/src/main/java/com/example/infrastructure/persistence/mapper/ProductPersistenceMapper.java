package com.example.infrastructure.persistence.mapper;

import com.example.domain.entity.Product;
import com.example.domain.valueobject.Money;
import com.example.domain.valueobject.ProductId;
import com.example.infrastructure.persistence.entity.ProductJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class ProductPersistenceMapper {

    public ProductJpaEntity toJpa (Product product){
        return new ProductJpaEntity(
                product.getId().value(),
                product.getName(),
                product.getPrice().amount(),
                product.isActive()
        );
    }

    public Product toDomain (ProductJpaEntity productJpaEntity){
        return Product.reconstitute(
                new ProductId(productJpaEntity.getId()),
                productJpaEntity.getName(),
                new Money(productJpaEntity.getPrice()),
                productJpaEntity.isActive()
        );
    }

}
