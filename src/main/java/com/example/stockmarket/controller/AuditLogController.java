package com.example.stockmarket.controller;

import com.example.stockmarket.dto.AuditLogResponse;
import com.example.stockmarket.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/log")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<AuditLogResponse> getLog() {
        return ResponseEntity.ok(auditLogService.getLog());
    }
}
