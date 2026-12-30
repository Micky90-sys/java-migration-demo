package com.example.orders.api;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Modern DTO: jakarta.validation + record (no boilerplate getters/setters). */
public record CreateProductRequest(
        @NotBlank(message = "sku is required") String sku,
        @NotBlank(message = "name is required") String name,
        @Min(value = 0, message = "quantityOnHand must be >= 0") int quantityOnHand,
        @NotNull(message = "unitPrice is required")
        @DecimalMin(value = "0.01", message = "unitPrice must be > 0") BigDecimal unitPrice) {
}
