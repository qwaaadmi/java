package com.shop.concurrency;

import java.math.BigDecimal;
import java.util.UUID;

public record DispatchResult(UUID orderId, String thread, BigDecimal total, String error) {
    public boolean isOk() { return error == null; }
}
