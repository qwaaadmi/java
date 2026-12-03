package com.shop.processing;

/**
 * Виняток, специфічний для узагальнень: через type erasure тип T відомий лише
 * через Class&lt;T&gt;, тож невідповідність перевіряється під час виконання.
 */
public class UnsupportedProductTypeException extends OrderProcessingException {
    public UnsupportedProductTypeException(Class<?> expected, Class<?> actual) {
        super("Процесор для %s не може обробити товар типу %s"
                .formatted(expected.getSimpleName(), actual.getSimpleName()));
    }
}
