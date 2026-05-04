package com.example.stockmarket.dto;

/**
 * Represents a stock with its name and quantity.
 * Used in both bank and wallet responses.
 */
public record StockDto(String name, long quantity) {
}
