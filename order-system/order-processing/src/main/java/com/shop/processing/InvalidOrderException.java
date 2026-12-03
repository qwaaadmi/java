package com.shop.processing;

import java.util.UUID;

public class InvalidOrderException extends OrderProcessingException {
    public InvalidOrderException(UUID orderId, String rule) {
        super("Замовлення %s порушує правило: %s".formatted(orderId, rule));
    }
}
