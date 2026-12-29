package com.example.orders.repository;

import com.example.orders.model.Product;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/** In-memory repository, legacy style: synchronized HashMap access. */
@Repository
public class ProductRepository {

    private final Map<Long, Product> store = new HashMap<Long, Product>();
    private final AtomicLong sequence = new AtomicLong(0L);

    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(sequence.incrementAndGet());
        }
        synchronized (store) {
            store.put(product.getId(), product);
        }
        return product;
    }

    public Optional<Product> findById(Long id) {
        synchronized (store) {
            Product product = store.get(id);
            if (product == null) {
                return Optional.empty();
            }
            return Optional.of(product);
        }
    }

    public List<Product> findAll() {
        synchronized (store) {
            return new ArrayList<Product>(store.values());
        }
    }
}
