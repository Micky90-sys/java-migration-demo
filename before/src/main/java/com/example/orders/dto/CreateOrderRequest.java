package com.example.orders.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/** Legacy DTO: javax.validation annotations, mutable POJO. */
public class CreateOrderRequest {

    @NotNull(message = "productId is required")
    private Long productId;

    @Min(value = 1, message = "quantity must be >= 1")
    private int quantity;

    public CreateOrderRequest() {
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
