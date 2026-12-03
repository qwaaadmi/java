package com.shop.processing;

import com.shop.model.Order;
import com.shop.model.Product;
import com.shop.processing.metrics.ProcessingStats;
import com.shop.storage.api.OrderRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Процесор замовлень для одного типу товару T.
 * Обмеження {@code T extends Product} гарантує, що система працює лише з Product та його підтипами.
 */
public class OrderProcessor<T extends Product> {

    /** Іменоване правило валідації: лямбда-предикат + повідомлення. */
    private record Rule<T extends Product>(String message, Predicate<Order<T>> test) {}

    private final Class<T> type;
    private final OrderRepository<T> repository;
    private final Function<Order<T>, BigDecimal> pricing;   // стратегія розрахунку ціни
    private final ProcessingStats stats = new ProcessingStats();

    private final List<Rule<T>> rules = List.of(
            new Rule<>("кількість має бути > 0", o -> o.quantity() > 0),
            new Rule<>("ціна має бути > 0", o -> o.product().getPrice().signum() > 0),
            new Rule<>("товар без назви", o -> o.product().getName() != null)
    );

    public OrderProcessor(Class<T> type, OrderRepository<T> repository,
                          Function<Order<T>, BigDecimal> pricing) {
        this.type = type;
        this.repository = repository;
        this.pricing = pricing;
    }

    public Class<T> type() { return type; }
    public ProcessingStats stats() { return stats; }

    public boolean accepts(Order<?> order) { return type.isInstance(order.product()); }

    /** Типобезпечна обробка. */
    public BigDecimal process(Order<T> order) throws OrderProcessingException {
        for (Rule<T> rule : rules) {
            if (!rule.test().test(order)) {
                stats.failure();
                throw new InvalidOrderException(order.id(), rule.message());
            }
        }
        BigDecimal total = pricing.apply(order);
        repository.save(order);
        stats.success(total);
        return total;
    }

    /** Обробка «сирого» замовлення з перевіркою типу під час виконання. */
    public BigDecimal processUnchecked(Order<?> order) throws OrderProcessingException {
        if (!accepts(order)) {
            stats.failure();
            throw new UnsupportedProductTypeException(type, order.product().getClass());
        }
        @SuppressWarnings("unchecked")
        Order<T> typed = (Order<T>) order;      // безпечно: тип щойно перевірено через type.isInstance
        return process(typed);
    }
}
