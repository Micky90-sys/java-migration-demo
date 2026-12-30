package com.example.orders.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Legacy-style entity: mutable POJO, hand-written getters/setters,
 * java.util.Date, no equals/hashCode helpers.
 */
public class Product {

    private Long id;
    private String sku;
    private String name;
    private int quantityOnHand;
    private BigDecimal unitPrice;
    private Date createdAt;

    public Product() {
    }

    public Product(Long id, String sku, String name, int quantityOnHand,
            BigDecimal unitPrice, Date createdAt) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.quantityOnHand = quantityOnHand;
        this.unitPrice = unitPrice;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantityOnHand() {
        return quantityOnHand;
    }

    public void setQuantityOnHand(int quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Product{");
        sb.append("id=").append(id);
        sb.append(", sku='").append(sku).append('\'');
        sb.append(", name='").append(name).append('\'');
        sb.append(", quantityOnHand=").append(quantityOnHand);
        sb.append(", unitPrice=").append(unitPrice);
        sb.append('}');
        return sb.toString();
    }
}
