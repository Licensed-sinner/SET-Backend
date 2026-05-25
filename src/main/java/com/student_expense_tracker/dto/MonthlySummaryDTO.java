package com.student_expense_tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * DTO for expense summary/report.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthlySummaryDTO {
    private Integer year;
    private Integer month;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalSpent;
    private Long expenseCount;
    private Map<String, BigDecimal> categoryBreakdown;
    private BigDecimal budgetAmount;
    private BigDecimal budgetRemaining;
    private Double budgetPercentageUsed;
}
