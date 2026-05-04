package com.example.stockmarket.dto;

import java.util.List;

/**
 * Response body for GET /stocks.
 */
public record BankStocksResponse(List<StockDto> stocks) {
}
