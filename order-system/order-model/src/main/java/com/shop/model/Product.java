package com.shop.model;

import java.math.BigDecimal;
import java.util.UUID;

/** Базовий тип товару. Усі узагальнення системи обмежені як {@code <T extends Product>}. */
public abstract class Product {
    private final UUID id;
    private final String name;
    private final BigDecimal price;

    protected Product(UUID id, String name, BigDecimal price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }

    public abstract String category();

    @Override
    public String toString() {
        return "%s[%s, %.2f]".formatted(category(), name, price);
    }
}
