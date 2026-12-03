/** Зберігання замовлень. Реалізація (internal) схована від інших модулів. */
module order.storage {
    requires transitive order.model;   // у публічному API фігурують Order/Product
    exports com.shop.storage.api;
    // com.shop.storage.internal НЕ експортується -> недоступний ззовні (сильна інкапсуляція)
}
