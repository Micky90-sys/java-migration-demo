package com.example.orders.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import com.example.orders.model.Order;
import org.springframework.stereotype.Repository;

/** In-memory repository, legacy style: synchronized HashMap access. */
@Repository
public class OrderRepository {

    private final Map<Long, Order> store = new HashMap<Long, Order>();
    private final AtomicLong sequence = new AtomicLong(0L);

    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(sequence.incrementAndGet());
        }
        synchronized (store) {
            store.put(order.getId(), order);
        }
        return order;
    }

    public List<Order> findAll() {
        synchronized (store) {
            return new ArrayList<Order>(store.values());
        }
    }
}
