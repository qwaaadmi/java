/** Бізнес-логіка обробки замовлень. */
module order.processing {
    requires transitive order.model;
    requires transitive order.storage;

    exports com.shop.processing;
    // кваліфікований експорт: статистику бачить ЛИШЕ модуль order.concurrency
    exports com.shop.processing.metrics to order.concurrency;
}
