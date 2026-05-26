package com.example.stockmarket.service;

import com.example.stockmarket.dto.AuditLogEntryDto;
import com.example.stockmarket.dto.AuditLogResponse;
import com.example.stockmarket.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    /**
     * Returns all audit log entries in insertion order.
     * Maximum 10 000 entries.
     */
    @Transactional(readOnly = true)
    public AuditLogResponse getLog() {
        List<AuditLogEntryDto> entries = auditLogRepository.findAllByOrderByIdAsc(PageRequest.of(0, 10_000)).stream()
                .map(e -> new AuditLogEntryDto(e.getType(), e.getWalletId(), e.getStockName()))
                .toList();
        return new AuditLogResponse(entries);
    }
}
