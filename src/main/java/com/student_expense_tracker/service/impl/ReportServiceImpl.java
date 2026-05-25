package com.student_expense_tracker.service.impl;

import com.student_expense_tracker.dto.MonthlySummaryDTO;
import com.student_expense_tracker.entity.Budget;
import com.student_expense_tracker.exception.ResourceNotFoundException;
import com.student_expense_tracker.repository.BudgetRepository;
import com.student_expense_tracker.repository.ExpenseRepository;
import com.student_expense_tracker.repository.UserRepository;
import com.student_expense_tracker.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementation of ReportService for generating expense summaries.
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {
    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;

    public ReportServiceImpl(
            ExpenseRepository expenseRepository,
            BudgetRepository budgetRepository,
            UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.budgetRepository = budgetRepository;
        this.userRepository = userRepository;
    }

    @Override
    public MonthlySummaryDTO getMonthlySummary(Long userId, int year, int month) {
        userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        return getDateRangeSummary(userId, startDate, endDate);
    }

    @Override
    public MonthlySummaryDTO getDateRangeSummary(Long userId, LocalDate startDate, LocalDate endDate) {
        userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Get total spent
        BigDecimal totalSpent = expenseRepository.sumExpensesByUserAndDateRange(userId, startDate, endDate);
        
        // Get expense count
        Long expenseCount = expenseRepository.countExpensesByUserAndDateRange(userId, startDate, endDate);
        
        // Get category breakdown
        List<Object[]> categoryData = expenseRepository.getCategoryBreakdown(userId, startDate, endDate);
        Map<String, BigDecimal> categoryBreakdown = new HashMap<>();
        for (Object[] row : categoryData) {
            String categoryName = (String) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            categoryBreakdown.put(categoryName, amount);
        }

        // Get budget for this period if exists
        Optional<Budget> budgetOpt = budgetRepository.findActiveBudgetForDateAndUser(userId, startDate);
        
        MonthlySummaryDTO summary = new MonthlySummaryDTO();
        summary.setYear(startDate.getYear());
        summary.setMonth(startDate.getMonthValue());
        summary.setStartDate(startDate);
        summary.setEndDate(endDate);
        summary.setTotalSpent(totalSpent);
        summary.setExpenseCount(expenseCount);
        summary.setCategoryBreakdown(categoryBreakdown);

        if (budgetOpt.isPresent()) {
            Budget budget = budgetOpt.get();
            summary.setBudgetAmount(budget.getAmount());
            BigDecimal budgetRemaining = budget.getAmount().subtract(totalSpent);
            summary.setBudgetRemaining(budgetRemaining);
            double budgetPercentageUsed = budget.getAmount().doubleValue() > 0
                ? (totalSpent.doubleValue() / budget.getAmount().doubleValue()) * 100
                : 0;
            summary.setBudgetPercentageUsed(budgetPercentageUsed);
        }

        return summary;
    }
}
