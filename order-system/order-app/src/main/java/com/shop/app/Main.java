package com.shop.app;

import com.github.javafaker.Faker;
import com.shop.concurrency.DispatchResult;
import com.shop.concurrency.OrderDispatcher;
import com.shop.model.Clothing;
import com.shop.model.Electronics;
import com.shop.model.Order;
import com.shop.model.Product;
import com.shop.processing.OrderProcessor;
import com.shop.storage.api.OrderRepository;
import com.shop.storage.api.StorageFactory;
// import com.shop.storage.internal.InMemoryOrderRepository;  // помилка компіляції: пакет не експортується
// import com.shop.processing.metrics.ProcessingStats;        // помилка: експорт лише для order.concurrency

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Main {
    private static final Faker FAKER = new Faker();

    public static void main(String[] args) {
        OrderRepository<Electronics> electronicsRepo = StorageFactory.inMemory();
        OrderRepository<Clothing> clothingRepo = StorageFactory.inMemory();

        // Method reference як стратегія ціноутворення + лямбда для одягу (знижка 10%)
        var electronicsProcessor = new OrderProcessor<>(Electronics.class, electronicsRepo, Main::electronicsTotal);
        var clothingProcessor = new OrderProcessor<>(Clothing.class, clothingRepo,
                o -> o.product().getPrice()
                        .multiply(BigDecimal.valueOf(o.quantity()))
                        .multiply(new BigDecimal("0.90"))
                        .setScale(2, RoundingMode.HALF_UP));

        List<Order<? extends Product>> orders = new ArrayList<>();
        IntStream.range(0, 15).forEach(i -> orders.add(Order.of(randomElectronics(), qty())));
        IntStream.range(0, 15).forEach(i -> orders.add(Order.of(randomClothing(), qty())));
        orders.add(Order.of(randomClothing(), 0));       // навмисно некоректне замовлення

        try (OrderDispatcher dispatcher = new OrderDispatcher(4)) {
            dispatcher.register(electronicsProcessor).register(clothingProcessor);

            List<DispatchResult> results = dispatcher.dispatchAll(orders);

            Map<Boolean, List<DispatchResult>> split =
                    results.stream().collect(Collectors.partitioningBy(DispatchResult::isOk));
            System.out.printf("Успішно: %d, з помилками: %d%n",
                    split.get(true).size(), split.get(false).size());
            split.get(false).forEach(r -> System.out.println("  ✗ " + r.error()));

            System.out.println("Потоки, що працювали: " +
                    results.stream().map(DispatchResult::thread).distinct().sorted().toList());
            System.out.println("Статистика:");
            dispatcher.printStats();
        }

        // Фільтрація збережених замовлень лямбда-виразом
        System.out.println("\nЕлектроніка, кількість >= 3:");
        electronicsRepo.findBy(o -> o.quantity() >= 3)
                .forEach(o -> System.out.println("  " + o.quantity() + " x " + o.product()));

        printSummary("Electronics", electronicsRepo);
        printSummary("Clothing", clothingRepo);
    }

    private static <T extends Product> void printSummary(String title, OrderRepository<T> repo) {
        System.out.printf("%s у сховищі: %d%n", title, repo.count());
    }

    /** Ціна електроніки з ПДВ 20% — передається як Main::electronicsTotal. */
    private static BigDecimal electronicsTotal(Order<Electronics> o) {
        return o.product().getPrice()
                .multiply(BigDecimal.valueOf(o.quantity()))
                .multiply(new BigDecimal("1.20"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private static int qty() { return FAKER.number().numberBetween(1, 6); }

    private static Electronics randomElectronics() {
        return Electronics.builder()
                .id(java.util.UUID.randomUUID())
                .name(FAKER.commerce().productName())
                .price(BigDecimal.valueOf(FAKER.number().randomDouble(2, 50, 2000)))
                .brand(FAKER.company().name())
                .warrantyMonths(FAKER.number().numberBetween(6, 37))
                .build();
    }

    private static Clothing randomClothing() {
        return Clothing.builder()
                .id(java.util.UUID.randomUUID())
                .name(FAKER.commerce().productName())
                .price(BigDecimal.valueOf(FAKER.number().randomDouble(2, 10, 300)))
                .size(FAKER.options().option("XS", "S", "M", "L", "XL"))
                .material(FAKER.commerce().material())
                .build();
    }
}
