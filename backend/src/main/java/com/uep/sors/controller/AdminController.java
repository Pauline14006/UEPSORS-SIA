package com.uep.sors.controller;

import com.uep.sors.entity.AuditLog;
import com.uep.sors.messaging.DeadLetterStore;
import com.uep.sors.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Governance views for administrators. URL rule /api/admin/** already requires ADMIN. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AuditLogRepository auditLogRepository;
    private final DeadLetterStore deadLetterStore;

    @GetMapping("/audit-logs")
    public List<AuditLog> auditLogs() {
        return auditLogRepository.findTop100ByOrderByCreatedAtDesc();
    }

    /** Fallback dead letters (only used when RabbitMQ is unavailable; otherwise see the DLQ in CloudAMQP). */
    @GetMapping("/dead-letters")
    public List<DeadLetterStore.DeadLetter> deadLetters() {
        return deadLetterStore.list();
    }
}
