package com.shop.storage.internal;

import com.shop.model.Order;
import com.shop.model.Product;
import com.shop.storage.api.OrderRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/** Потокобезпечна реалізація; пакет не експортується. */
public final class InMemoryOrderRepository<T extends Product> implements OrderRepository<T> {
    private final Map<UUID, Order<T>> data = new ConcurrentHashMap<>();

    @Override public void save(Order<T> order) { data.put(order.id(), order); }
    @Override public Optional<Order<T>> findById(UUID id) { return Optional.ofNullable(data.get(id)); }
    @Override public List<Order<T>> findAll() { return List.copyOf(data.values()); }
    @Override public List<Order<T>> findBy(Predicate<? super Order<T>> filter) {
        return data.values().stream().filter(filter).toList();
    }
    @Override public int count() { return data.size(); }
}
