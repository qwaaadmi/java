package com.shop.processing;

/** Базовий перевірюваний виняток обробки. */
public class OrderProcessingException extends Exception {
    public OrderProcessingException(String message) { super(message); }
}
