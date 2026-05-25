package com.student_expense_tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for budget status information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetStatusDTO {
    private Long budgetId;
    private BigDecimal budgetAmount;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private BigDecimal totalSpent;
    private BigDecimal remainingAmount;
    private Double percentageUsed;
    private Boolean isExceeded;
}
