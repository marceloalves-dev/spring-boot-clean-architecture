package com.example.infrastructure.persistence.repository;

import com.example.infrastructure.persistence.entity.ProductJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface ProductJpaRepository extends JpaRepository<ProductJpaEntity, UUID> {

    Optional<ProductJpaEntity> findByName(String name);

    boolean existsByNameAndIdNot(String name, UUID id);

    // JPQL escrito a mao: filtros opcionais (NULL = ignora o limite) + somente ativos.
    // A ordenacao e a paginacao (LIMIT/OFFSET) vem do Pageable. O retorno Page<> faz o
    // Spring Data disparar TAMBEM um count(*) pra preencher totalElements/totalPages.
    @Query("""
            SELECT p FROM ProductJpaEntity p
            WHERE p.active = true
              AND (:minPrice IS NULL OR p.price >= :minPrice)
              AND (:maxPrice IS NULL OR p.price <= :maxPrice)
            """)
    Page<ProductJpaEntity> findActiveInPriceRange(@Param("minPrice") BigDecimal minPrice,
                                                  @Param("maxPrice") BigDecimal maxPrice,
                                                  Pageable pageable);
}
