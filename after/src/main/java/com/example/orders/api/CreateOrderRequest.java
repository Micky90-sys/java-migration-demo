package com.example.orders.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Modern DTO: jakarta.validation + record. */
public record CreateOrderRequest(
        @NotNull(message = "productId is required") Long productId,
        @Min(value = 1, message = "quantity must be >= 1") int quantity) {
}
