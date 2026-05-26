package com.example.stockmarket.repository;

import com.example.stockmarket.model.AuditLogEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLogEntry, Long> {

    /**
     * Returns all audit log entries in insertion order (by ID ascending).
     */
    Page<AuditLogEntry> findAllByOrderByIdAsc(Pageable pageable);
}
