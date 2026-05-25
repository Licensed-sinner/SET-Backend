package com.student_expense_tracker.service.impl;

import com.student_expense_tracker.entity.AuditLog;
import com.student_expense_tracker.entity.User;
import com.student_expense_tracker.exception.ResourceNotFoundException;
import com.student_expense_tracker.repository.AuditLogRepository;
import com.student_expense_tracker.repository.UserRepository;
import com.student_expense_tracker.service.AuditLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of AuditLogService for logging important actions.
 */
@Slf4j
@Service
@Transactional
public class AuditLogServiceImpl implements AuditLogService {
    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository, UserRepository userRepository) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void logAction(Long userId, String action, String entityType, Long entityId, String payload) {
        try {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            AuditLog auditLog = new AuditLog();
            auditLog.setUser(user);
            auditLog.setAction(action);
            auditLog.setEntityType(entityType);
            auditLog.setEntityId(entityId);
            auditLog.setPayload(payload);

            auditLogRepository.save(auditLog);
            log.debug("Audit log created: action={}, entity={}, entityId={}", action, entityType, entityId);
        } catch (Exception ex) {
            log.error("Error creating audit log: {}", ex.getMessage());
            // Don't throw exception - logging failures shouldn't break the main operation
        }
    }
}
