package com.example.domain.valueobject;

import com.example.domain.exception.DomainException;

import java.math.BigDecimal;

public record Money(BigDecimal amount) {

    public Money {
        if (amount == null){
            throw new DomainException("Amount is required");
        }

        if(amount.signum() < 0){
            throw new DomainException("Amount cannot be negative");
        }

    }

    public static Money of(double value){
        return new Money(BigDecimal.valueOf(value));
    }

}
