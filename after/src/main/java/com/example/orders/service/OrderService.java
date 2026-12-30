package com.example.orders.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.example.orders.api.CreateOrderRequest;
import com.example.orders.api.CreateProductRequest;
import com.example.orders.domain.Order;
import com.example.orders.domain.Product;
import com.example.orders.repository.OrderRepository;
import com.example.orders.repository.ProductRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public OrderService(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    public Product createProduct(CreateProductRequest request) {
        var product = new Product(null, request.sku(), request.name(),
                request.quantityOnHand(), request.unitPrice(), Instant.now());
        return productRepository.save(product);
    }

    public List<Product> listProducts() {
        return productRepository.findAll();
    }

    public Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Order placeOrder(CreateOrderRequest request) {
        var product = getProduct(request.productId());

        // Pattern matching + switch expression classify the stock situation
        // before any state changes.
        var outcome = switch (Integer.compare(product.quantityOnHand(), request.quantity())) {
            case -1 -> "insufficient";
            default -> "ok";
        };
        if ("insufficient".equals(outcome)) {
            throw new InsufficientStockException("""
                    Insufficient stock for product %d: requested %d, available %d"""
                    .formatted(product.id(), request.quantity(), product.quantityOnHand()));
        }

        product.reserve(request.quantity());
        productRepository.save(product);

        var total = product.unitPrice().multiply(BigDecimal.valueOf(request.quantity()));
        var order = new Order(null, product.id(), request.quantity(), total,
                Order.OrderStatus.CONFIRMED, Instant.now());
        return orderRepository.save(order);
    }

    public List<Order> listOrders() {
        return orderRepository.findAll();
    }
}
