package com.example.stockmarket.exception;

/**
 * Thrown when a trade cannot be completed due to insufficient stock quantity.
 * Maps to HTTP 400.
 */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String message) {
        super(message);
    }
}
