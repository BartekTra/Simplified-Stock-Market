package com.example.stockmarket.dto;

import java.util.List;

/**
 * Response body for GET /wallets/{wallet_id}.
 */
public record WalletResponse(String id, List<StockDto> stocks) {
}
