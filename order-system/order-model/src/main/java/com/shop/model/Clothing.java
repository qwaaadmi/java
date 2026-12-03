package com.shop.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public final class Clothing extends Product {
    private final String size;
    private final String material;

    @Builder
    private Clothing(UUID id, String name, BigDecimal price, String size, String material) {
        super(id, name, price);
        this.size = size;
        this.material = material;
    }

    @Override
    public String category() { return "Clothing"; }
}
