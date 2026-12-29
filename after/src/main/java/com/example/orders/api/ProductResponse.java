package com.example.orders.api;

import com.example.orders.domain.Product;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(Long id,
                              String sku,
                              String name,
                              int quantityOnHand,
                              BigDecimal unitPrice,
                              Instant createdAt) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.id(), product.sku(), product.name(),
                product.quantityOnHand(), product.unitPrice(), product.createdAt());
    }
}
