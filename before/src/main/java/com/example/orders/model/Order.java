package com.example.orders.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Legacy-style order POJO. Status is a plain String with public constants
 * instead of an enum.
 */
public class Order {

    public static final String STATUS_CONFIRMED = "CONFIRMED";

    private Long id;
    private Long productId;
    private int quantity;
    private BigDecimal totalPrice;
    private String status;
    private Date createdAt;

    public Order() {
    }

    public Order(Long id, Long productId, int quantity, BigDecimal totalPrice,
            String status, Date createdAt) {
        this.id = id;
        this.productId = productId;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
