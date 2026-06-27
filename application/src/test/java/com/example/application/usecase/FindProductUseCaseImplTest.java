package com.example.application.usecase;

import com.example.application.dto.FindProductQuery;
import com.example.application.exception.ResourceNotFoundException;
import com.example.application.port.out.ProductRepository;
import com.example.domain.entity.Product;
import com.example.domain.valueobject.Money;
import com.example.domain.valueobject.ProductId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@DisplayName("FindProductUseCaseImpl")
class FindProductUseCaseImplTest {

    @Mock
    ProductRepository repository;

    @InjectMocks
    FindProductUseCaseImpl useCase;

    @Test
    @DisplayName("returns the product result when it exists")
    void returnsResult_whenFound() {
        var product = Product.create("Notebook", Money.of(100));
        given(repository.findById(any(ProductId.class))).willReturn(Optional.of(product));

        var result = useCase.execute(new FindProductQuery(UUID.randomUUID()));

        assertThat(result.id()).isEqualTo(product.getId().value());
        assertThat(result.name()).isEqualTo("Notebook");
    }

    @Test
    @DisplayName("throws ResourceNotFoundException when the product does not exist")
    void throws_whenNotFound() {
        var id = UUID.randomUUID();
        given(repository.findById(any(ProductId.class))).willReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(new FindProductQuery(id)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }
}
