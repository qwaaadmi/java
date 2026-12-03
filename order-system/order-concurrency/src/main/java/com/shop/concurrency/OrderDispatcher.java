package com.shop.concurrency;

import com.shop.model.Order;
import com.shop.model.Product;
import com.shop.processing.OrderProcessingException;
import com.shop.processing.OrderProcessor;
import com.shop.processing.metrics.ProcessingStats;   // доступно завдяки кваліфікованому exports

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Розподіляє змішаний потік замовлень між процесорами, виконуючи їх у пулі потоків. */
public final class OrderDispatcher implements AutoCloseable {
    private final ExecutorService pool;
    private final List<OrderProcessor<? extends Product>> processors = new CopyOnWriteArrayList<>();

    public OrderDispatcher(int threads) {
        this.pool = Executors.newFixedThreadPool(threads);
    }

    public <T extends Product> OrderDispatcher register(OrderProcessor<T> processor) {
        processors.add(processor);
        return this;
    }

    public List<DispatchResult> dispatchAll(Collection<? extends Order<? extends Product>> orders) {
        List<CompletableFuture<DispatchResult>> futures = orders.stream()
                .map(o -> CompletableFuture.supplyAsync(() -> route(o), pool))   // лямбда -> завдання
                .toList();
        return futures.stream().map(CompletableFuture::join).toList();            // method reference
    }

    private DispatchResult route(Order<?> order) {
        String thread = Thread.currentThread().getName();
        var processor = processors.stream().filter(p -> p.accepts(order)).findFirst();
        if (processor.isEmpty()) {
            return new DispatchResult(order.id(), thread, null,
                    "немає процесора для " + order.product().getClass().getSimpleName());
        }
        try {
            return new DispatchResult(order.id(), thread, processor.get().processUnchecked(order), null);
        } catch (OrderProcessingException e) {
            return new DispatchResult(order.id(), thread, null, e.getMessage());
        }
    }

    public void printStats() {
        processors.forEach(p -> {
            ProcessingStats s = p.stats();
            System.out.printf("  %-12s %s%n", p.type().getSimpleName(), s);
        });
    }

    @Override
    public void close() {
        pool.shutdown();
        try {
            if (!pool.awaitTermination(10, TimeUnit.SECONDS)) pool.shutdownNow();
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
