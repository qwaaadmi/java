/** Точка входу: генерація даних (JavaFaker) і запуск системи. */
module order.app {
    requires order.model;
    requires order.storage;
    requires order.processing;
    requires order.concurrency;
    requires javafaker;     // automatic module (javafaker-1.0.2.jar)
}
