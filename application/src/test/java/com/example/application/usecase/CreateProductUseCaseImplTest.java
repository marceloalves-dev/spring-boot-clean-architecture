package com.example.application.usecase;

import com.example.application.dto.CreateProductCommand;
import com.example.application.port.out.ProductRepository;
import com.example.domain.entity.Product;
import com.example.domain.exception.DomainException;
import com.example.domain.valueobject.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateProductUseCaseImpl")
class CreateProductUseCaseImplTest {

    @Mock
    ProductRepository repository;

    @InjectMocks
    CreateProductUseCaseImpl useCase;

    @Test
    @DisplayName("persists the product and returns the result when command is valid")
    void persistsAndReturnsResult() {
        var command = new CreateProductCommand("Notebook", Money.of(4999.99));
        // o save devolve o proprio Product que recebeu (simula o "salvou e retornou")
        given(repository.save(any(Product.class))).willAnswer(invocation -> invocation.getArgument(0));

        var result = useCase.execute(command);

        assertThat(result).isNotNull();
        assertThat(result.id()).isNotNull();
        assertThat(result.name()).isEqualTo("Notebook");
        assertThat(result.price()).isEqualByComparingTo("4999.99");
        verify(repository).save(any(Product.class));
    }

    @Test
    @DisplayName("propagates DomainException and never persists when name is blank")
    void throwsAndDoesNotPersist_whenNameIsBlank() {
        var command = new CreateProductCommand("", Money.of(100));

        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(DomainException.class);
        verify(repository, never()).save(any());
    }
}
