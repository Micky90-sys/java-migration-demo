package com.example.orders.service;

import com.example.orders.api.CreateOrderRequest;
import com.example.orders.api.CreateProductRequest;
import com.example.orders.domain.Order;
import com.example.orders.repository.OrderRepository;
import com.example.orders.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderServiceTest {

    private OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(new ProductRepository(), new OrderRepository());
    }

    private com.example.orders.domain.Product sampleProduct() {
        return service.createProduct(new CreateProductRequest(
                "WIDGET-1", "Widget", 10, new BigDecimal("12.50")));
    }

    @Test
    void placeOrderDecrementsStockAndComputesTotal() {
        var product = sampleProduct();

        var order = service.placeOrder(new CreateOrderRequest(product.id(), 3));

        assertEquals(Order.OrderStatus.CONFIRMED, order.status());
        assertEquals(0, new BigDecimal("37.50").compareTo(order.totalPrice()));
        assertEquals(7, service.getProduct(product.id()).quantityOnHand());
    }

    @Test
    void placeOrderWithInsufficientStockFails() {
        var product = sampleProduct();

        assertThrows(InsufficientStockException.class,
                () -> service.placeOrder(new CreateOrderRequest(product.id(), 11)));
        assertEquals(10, service.getProduct(product.id()).quantityOnHand());
    }

    @Test
    void getUnknownProductFails() {
        assertThrows(ProductNotFoundException.class, () -> service.getProduct(999L));
    }
}
