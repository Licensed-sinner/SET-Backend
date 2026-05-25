package com.student_expense_tracker.service;

import com.student_expense_tracker.dto.MonthlySummaryDTO;

import java.time.LocalDate;

/**
 * Service interface for report/summary operations.
 */
public interface ReportService {
    MonthlySummaryDTO getMonthlySummary(Long userId, int year, int month);
    MonthlySummaryDTO getDateRangeSummary(Long userId, LocalDate startDate, LocalDate endDate);
}
