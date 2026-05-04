package com.example.stockmarket.exception;

/**
 * Thrown when a referenced stock does not exist in the bank at all.
 * Maps to HTTP 404.
 */
public class StockNotFoundException extends RuntimeException {

    public StockNotFoundException(String stockName) {
        super("Stock not found: " + stockName);
    }
}
