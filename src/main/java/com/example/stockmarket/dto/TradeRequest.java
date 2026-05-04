package com.example.stockmarket.dto;

/**
 * Request body for POST /wallets/{wallet_id}/stocks/{stock_name}.
 * Type must be "buy" or "sell".
 */
public record TradeRequest(String type) {
}
