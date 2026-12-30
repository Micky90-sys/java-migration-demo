package com.example.orders.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import com.example.orders.dto.CreateOrderRequest;
import com.example.orders.dto.CreateProductRequest;
import com.example.orders.model.Order;
import com.example.orders.model.Product;
import com.example.orders.repository.OrderRepository;
import com.example.orders.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class OrderServiceTest {

    private OrderService service;

    @BeforeEach
    public void setUp() {
        service = new OrderService(new ProductRepository(), new OrderRepository());
    }

    private Product sampleProduct() {
        CreateProductRequest request = new CreateProductRequest();
        request.setSku("WIDGET-1");
        request.setName("Widget");
        request.setQuantityOnHand(10);
        request.setUnitPrice(new BigDecimal("12.50"));
        return service.createProduct(request);
    }

    @Test
    public void placeOrderDecrementsStockAndComputesTotal() {
        Product product = sampleProduct();

        CreateOrderRequest orderRequest = new CreateOrderRequest();
        orderRequest.setProductId(product.getId());
        orderRequest.setQuantity(3);

        Order order = service.placeOrder(orderRequest);

        assertEquals(Order.STATUS_CONFIRMED, order.getStatus());
        assertEquals(0, new BigDecimal("37.50").compareTo(order.getTotalPrice()));
        assertEquals(7, service.getProduct(product.getId()).getQuantityOnHand());
    }

    @Test
    public void placeOrderWithInsufficientStockFails() {
        Product product = sampleProduct();

        CreateOrderRequest orderRequest = new CreateOrderRequest();
        orderRequest.setProductId(product.getId());
        orderRequest.setQuantity(11);

        assertThrows(InsufficientStockException.class, () -> service.placeOrder(orderRequest));
        assertEquals(10, service.getProduct(product.getId()).getQuantityOnHand());
    }

    @Test
    public void getUnknownProductFails() {
        assertThrows(ProductNotFoundException.class, () -> service.getProduct(999L));
    }
}
