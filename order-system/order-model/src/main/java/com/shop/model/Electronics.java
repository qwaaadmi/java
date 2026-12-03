package com.shop.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public final class Electronics extends Product {
    private final String brand;
    private final int warrantyMonths;

    // @Builder на конструкторі — найпростіший спосіб отримати builder разом із полями суперкласу
    @Builder
    private Electronics(UUID id, String name, BigDecimal price, String brand, int warrantyMonths) {
        super(id, name, price);
        this.brand = brand;
        this.warrantyMonths = warrantyMonths;
    }

    @Override
    public String category() { return "Electronics"; }
}
