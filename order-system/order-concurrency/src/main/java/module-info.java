/** Керування потоками: пул, маршрутизація замовлень до процесорів. */
module order.concurrency {
    requires transitive order.model;
    requires transitive order.processing;   // OrderProcessor фігурує в публічному API
    exports com.shop.concurrency;
}
