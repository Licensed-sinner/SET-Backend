package com.student_expense_tracker.service;

/**
 * Service interface for audit logging operations.
 */
public interface AuditLogService {
    void logAction(Long userId, String action, String entityType, Long entityId, String payload);
}
