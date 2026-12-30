package com.example.orders.repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import com.example.orders.domain.Product;
import org.springframework.stereotype.Repository;

/** In-memory repository, modern style: ConcurrentHashMap, no synchronized blocks. */
@Repository
public class ProductRepository {

    private final ConcurrentMap<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public Product save(Product product) {
        if (product.id() == null) {
            product.assignId(sequence.incrementAndGet());
        }
        store.put(product.id(), product);
        return product;
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Product> findAll() {
        return List.copyOf(store.values());
    }
}
