package com.example.domain.entity;

import com.example.domain.exception.DomainException;
import com.example.domain.valueobject.Money;
import com.example.domain.valueobject.ProductId;

public class Product {

    private final ProductId id;
    private String name;
    private Money price;
    private boolean active;

    private Product(ProductId id, String name, Money price, boolean active) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.active = active;
    }

    public static Product reconstitute(ProductId id, String name, Money price, boolean active) {
        return new Product(id, name, price, active);
    }

    public static Product create(String name, Money price) {
        if (name == null || name.isBlank()) {
            throw new DomainException("Name is required");
        }
        if (price == null) {
            throw new DomainException("Price is required");
        }
        return new Product(ProductId.generate(), name, price, true);
    }

    public void rename(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new DomainException("Name is required");
        }
        this.name = newName;
    }

    public void changePrice(Money newPrice) {
        if (newPrice == null) {
            throw new DomainException("Price is required");
        }
        this.price = newPrice;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public ProductId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Money getPrice() {
        return price;
    }

    public boolean isActive() {
        return active;
    }
}
