package com.example.orders.service;

import com.example.orders.dto.CreateOrderRequest;
import com.example.orders.dto.CreateProductRequest;
import com.example.orders.model.Order;
import com.example.orders.model.Product;
import com.example.orders.repository.OrderRepository;
import com.example.orders.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public OrderService(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    public Product createProduct(CreateProductRequest request) {
        Product product = new Product();
        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setQuantityOnHand(request.getQuantityOnHand());
        product.setUnitPrice(request.getUnitPrice());
        product.setCreatedAt(new Date());
        return productRepository.save(product);
    }

    public List<Product> listProducts() {
        return productRepository.findAll();
    }

    public Product getProduct(Long id) {
        Optional<Product> product = productRepository.findById(id);
        if (!product.isPresent()) {
            throw new ProductNotFoundException(id);
        }
        return product.get();
    }

    public Order placeOrder(CreateOrderRequest request) {
        Product product = getProduct(request.getProductId());

        if (product.getQuantityOnHand() < request.getQuantity()) {
            String message = "Insufficient stock for product " + product.getId()
                    + ": requested " + request.getQuantity()
                    + ", available " + product.getQuantityOnHand();
            throw new InsufficientStockException(message);
        }

        product.setQuantityOnHand(product.getQuantityOnHand() - request.getQuantity());
        productRepository.save(product);

        BigDecimal total = product.getUnitPrice().multiply(new BigDecimal(request.getQuantity()));

        Order order = new Order();
        order.setProductId(product.getId());
        order.setQuantity(request.getQuantity());
        order.setTotalPrice(total);
        order.setStatus(Order.STATUS_CONFIRMED);
        order.setCreatedAt(new Date());
        return orderRepository.save(order);
    }

    public List<Order> listOrders() {
        return orderRepository.findAll();
    }
}
