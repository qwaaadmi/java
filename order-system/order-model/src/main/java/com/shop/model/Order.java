package com.shop.model;

import java.util.UUID;

/** Замовлення на товар типу T (T обмежений зверху класом Product). */
public record Order<T extends Product>(UUID id, T product, int quantity) {
    public static <T extends Product> Order<T> of(T product, int quantity) {
        return new Order<>(UUID.randomUUID(), product, quantity);
    }
}
