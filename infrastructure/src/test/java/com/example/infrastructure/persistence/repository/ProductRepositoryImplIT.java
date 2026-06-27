package com.example.infrastructure.persistence.repository;

import com.example.application.port.out.ProductRepository;
import com.example.domain.entity.Product;
import com.example.domain.valueobject.Money;
import com.example.domain.valueobject.ProductId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@DisplayName("ProductRepositoryImpl (integracao com Postgres real)")
class ProductRepositoryImplIT {

    // Testcontainers sobe um Postgres descartavel so para este teste (isolado do docker-compose de dev).
    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    // Injeta a url/usuario/senha do container nas properties do Spring ANTES do contexto subir.
    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    // Injetamos a PORTA, nao a impl. Em runtime o Spring entrega o ProductRepositoryImpl.
    @Autowired
    ProductRepository repository;

    @Test
    @DisplayName("salva um Product e o encontra de volta pelo id")
    void savesAndFindsById() {
        var product = Product.create("Notebook", Money.of(4999.99));

        var saved = repository.save(product);
        var found = repository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(product.getId());
        assertThat(found.get().getName()).isEqualTo("Notebook");
        assertThat(found.get().getPrice().amount()).isEqualByComparingTo("4999.99");
    }

    @Test
    @DisplayName("retorna Optional vazio quando o id nao existe")
    void returnsEmpty_whenNotFound() {
        var found = repository.findById(ProductId.generate());

        assertThat(found).isEmpty();
    }
}
