package com.shop.storage.api;

import com.shop.model.Product;
import com.shop.storage.internal.InMemoryOrderRepository;

/** Єдина «точка входу»: клієнти не бачать конкретного класу реалізації. */
public final class StorageFactory {
    private StorageFactory() {}

    public static <T extends Product> OrderRepository<T> inMemory() {
        return new InMemoryOrderRepository<>();
    }
}
