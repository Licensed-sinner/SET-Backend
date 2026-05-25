package com.student_expense_tracker.controller;

import com.student_expense_tracker.dto.MonthlySummaryDTO;
import com.student_expense_tracker.service.ReportService;
import com.student_expense_tracker.util.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Controller for report/summary endpoints.
 */
@Slf4j
@RestController
@RequestMapping("/v1/reports")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ReportController {
    private final ReportService reportService;
    private final UserContext userContext;

    public ReportController(ReportService reportService, UserContext userContext) {
        this.reportService = reportService;
        this.userContext = userContext;
    }

    @GetMapping("/monthly")
    public ResponseEntity<MonthlySummaryDTO> getMonthlySummary(
            @RequestParam int year,
            @RequestParam int month,
            Authentication authentication) {
        log.info("Get monthly summary request: {}/{}", year, month);
        Long userId = userContext.getUserIdFromAuth(authentication);
        MonthlySummaryDTO summary = reportService.getMonthlySummary(userId, year, month);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/summary")
    public ResponseEntity<MonthlySummaryDTO> getDateRangeSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Authentication authentication) {
        log.info("Get date range summary request: {} to {}", startDate, endDate);
        Long userId = userContext.getUserIdFromAuth(authentication);
        MonthlySummaryDTO summary = reportService.getDateRangeSummary(userId, startDate, endDate);
        return ResponseEntity.ok(summary);
    }
}
