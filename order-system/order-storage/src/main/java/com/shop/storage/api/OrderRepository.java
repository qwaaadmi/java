package com.shop.storage.api;

import com.shop.model.Order;
import com.shop.model.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

public interface OrderRepository<T extends Product> {
    void save(Order<T> order);
    Optional<Order<T>> findById(UUID id);
    List<Order<T>> findAll();
    /** Фільтрація за довільним лямбда-предикатом. */
    List<Order<T>> findBy(Predicate<? super Order<T>> filter);
    int count();
}
