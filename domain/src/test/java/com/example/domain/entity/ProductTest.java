package com.example.domain.entity;

import com.example.domain.exception.DomainException;
import com.example.domain.valueobject.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Product")
class ProductTest {

    @Nested
    @DisplayName("create")
    class Create {

        @Test
        @DisplayName("returns a product with a generated id when data is valid")
        void returnsProduct_whenDataIsValid() {
            var product = Product.create("Notebook", Money.of(4999.99));

            assertThat(product).isNotNull();
            assertThat(product.getId()).isNotNull();
            assertThat(product.getName()).isEqualTo("Notebook");
            assertThat(product.getPrice()).isEqualTo(Money.of(4999.99));
        }

        @Test
        @DisplayName("generates a unique id per product")
        void generatesUniqueId() {
            var first = Product.create("Notebook", Money.of(100));
            var second = Product.create("Notebook", Money.of(100));

            assertThat(first.getId()).isNotEqualTo(second.getId());
        }

        @ParameterizedTest(name = "name = [{0}]")
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t"})
        @DisplayName("throws when name is null, empty or blank")
        void throws_whenNameIsBlank(String invalidName) {
            assertThatThrownBy(() -> Product.create(invalidName, Money.of(100)))
                    .isInstanceOf(DomainException.class)
                    .hasMessage("Name is required");
        }

        @Test
        @DisplayName("throws when price is null")
        void throws_whenPriceIsNull() {
            assertThatThrownBy(() -> Product.create("Notebook", null))
                    .isInstanceOf(DomainException.class)
                    .hasMessage("Price is required");
        }
    }

    @Nested
    @DisplayName("rename")
    class Rename {

        @Test
        @DisplayName("changes the name when the new name is valid")
        void changesName_whenValid() {
            var product = Product.create("Notebook", Money.of(100));

            product.rename("Ultrabook");

            assertThat(product.getName()).isEqualTo("Ultrabook");
        }

        @ParameterizedTest(name = "name = [{0}]")
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("throws and keeps the original name when the new name is blank")
        void throws_whenNewNameIsBlank(String invalidName) {
            var product = Product.create("Notebook", Money.of(100));

            assertThatThrownBy(() -> product.rename(invalidName))
                    .isInstanceOf(DomainException.class)
                    .hasMessage("Name is required");
            assertThat(product.getName()).isEqualTo("Notebook");
        }
    }

    @Nested
    @DisplayName("changePrice")
    class ChangePrice {

        @Test
        @DisplayName("changes the price when the new price is valid")
        void changesPrice_whenValid() {
            var product = Product.create("Notebook", Money.of(100));

            product.changePrice(Money.of(199.90));

            assertThat(product.getPrice()).isEqualTo(Money.of(199.90));
        }

        @Test
        @DisplayName("throws and keeps the original price when the new price is null")
        void throws_whenNewPriceIsNull() {
            var product = Product.create("Notebook", Money.of(100));

            assertThatThrownBy(() -> product.changePrice(null))
                    .isInstanceOf(DomainException.class)
                    .hasMessage("Price is required");
            assertThat(product.getPrice()).isEqualTo(Money.of(100));
        }
    }
}
