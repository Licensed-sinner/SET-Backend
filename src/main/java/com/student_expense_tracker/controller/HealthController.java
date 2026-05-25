package com.student_expense_tracker.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Health check endpoint for load balancers and deployment monitoring.
 * This endpoint is publicly accessible without authentication.
 */
@Slf4j
@RestController
@RequestMapping("/health")
public class HealthController {
    @Value("${spring.application.name:student-expense-tracker}")
    private String applicationName;

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("application", applicationName);
        response.put("timestamp", LocalDateTime.now());
        
        log.debug("Health check endpoint called");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/ready")
    public ResponseEntity<Map<String, Object>> ready() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "READY");
        response.put("application", applicationName);
        response.put("timestamp", LocalDateTime.now());
        
        log.debug("Readiness check endpoint called");
        return ResponseEntity.ok(response);
    }
}
