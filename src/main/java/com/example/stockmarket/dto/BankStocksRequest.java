package com.example.stockmarket.dto;

import java.util.List;

/**
 * Request body for POST /stocks.
 */
public record BankStocksRequest(List<StockDto> stocks) {
}
