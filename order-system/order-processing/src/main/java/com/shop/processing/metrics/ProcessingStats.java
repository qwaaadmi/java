package com.shop.processing.metrics;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/** Потокобезпечні лічильники (експортується кваліфіковано для order.concurrency). */
public final class ProcessingStats {
    private final AtomicInteger succeeded = new AtomicInteger();
    private final AtomicInteger failed = new AtomicInteger();
    private final AtomicReference<BigDecimal> revenue = new AtomicReference<>(BigDecimal.ZERO);

    public void success(BigDecimal total) {
        succeeded.incrementAndGet();
        revenue.accumulateAndGet(total, BigDecimal::add);   // method reference
    }
    public void failure() { failed.incrementAndGet(); }

    public int succeeded() { return succeeded.get(); }
    public int failed() { return failed.get(); }
    public BigDecimal revenue() { return revenue.get(); }

    @Override public String toString() {
        return "ok=%d, failed=%d, revenue=%.2f".formatted(succeeded(), failed(), revenue());
    }
}
