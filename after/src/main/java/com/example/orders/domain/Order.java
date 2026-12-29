package com.example.orders.domain;

import java.math.BigDecimal;
import java.time.Instant;

/** Immutable order: a record replaces the legacy POJO + String status constant. */
public record Order(Long id,
                    Long productId,
                    int quantity,
                    BigDecimal totalPrice,
                    OrderStatus status,
                    Instant createdAt) {

    public enum OrderStatus {
        CONFIRMED
    }

    public Order withId(long newId) {
        return new Order(newId, productId, quantity, totalPrice, status, createdAt);
    }
}
