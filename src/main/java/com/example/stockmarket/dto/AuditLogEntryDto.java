package com.example.stockmarket.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A single entry in the audit log response.
 * Uses snake_case JSON property names to match the API.
 */
public record AuditLogEntryDto(
        String type,
        @JsonProperty("wallet_id") String walletId,
        @JsonProperty("stock_name") String stockName
) {
}
