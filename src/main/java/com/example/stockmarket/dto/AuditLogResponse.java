package com.example.stockmarket.dto;

import java.util.List;

/**
 * Response body for GET /log.
 */
public record AuditLogResponse(List<AuditLogEntryDto> log) {
}
