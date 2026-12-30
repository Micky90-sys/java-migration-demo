package com.example.orders.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Modernised domain object: java.time.Instant instead of java.util.Date,
 * compact construction, no hand-built StringBuilder toString.
 * Stock is still mutable (it is the aggregate state), so this stays a class;
 * the immutable API payloads around it are records.
 */
public final class Product {

    private Long id;
    private final String sku;
    private final String name;
    private int quantityOnHand;
    private final BigDecimal unitPrice;
    private final Instant createdAt;

    public Product(Long id, String sku, String name, int quantityOnHand,
            BigDecimal unitPrice, Instant createdAt) {
        this.id = id;
        this.sku = Objects.requireNonNull(sku, "sku");
        this.name = Objects.requireNonNull(name, "name");
        this.quantityOnHand = quantityOnHand;
        this.unitPrice = Objects.requireNonNull(unitPrice, "unitPrice");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public Long id() {
        return id;
    }

    public void assignId(long id) {
        this.id = id;
    }

    public String sku() {
        return sku;
    }

    public String name() {
        return name;
    }

    public int quantityOnHand() {
        return quantityOnHand;
    }

    public BigDecimal unitPrice() {
        return unitPrice;
    }

    public Instant createdAt() {
        return createdAt;
    }

    /** Decrements stock; caller must have validated availability first. */
    public void reserve(int quantity) {
        this.quantityOnHand -= quantity;
    }

    @Override
    public String toString() {
        return "Product[id=%d, sku=%s, name=%s, quantityOnHand=%d, unitPrice=%s]"
                .formatted(id, sku, name, quantityOnHand, unitPrice);
    }
}
