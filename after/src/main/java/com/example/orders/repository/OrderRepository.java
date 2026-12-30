package com.example.orders.repository;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import com.example.orders.domain.Order;
import org.springframework.stereotype.Repository;

/** In-memory repository, modern style: records are immutable, safe to share. */
@Repository
public class OrderRepository {

    private final ConcurrentMap<Long, Order> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public Order save(Order order) {
        var saved = order.id() == null ? order.withId(sequence.incrementAndGet()) : order;
        store.put(saved.id(), saved);
        return saved;
    }

    public List<Order> findAll() {
        return List.copyOf(store.values());
    }
}
