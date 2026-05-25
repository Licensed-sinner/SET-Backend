package com.student_expense_tracker.service;

import com.student_expense_tracker.dto.BudgetDTO;
import com.student_expense_tracker.dto.BudgetStatusDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for budget operations.
 */
public interface BudgetService {
    BudgetDTO createBudget(Long userId, BudgetDTO budgetDTO);
    BudgetDTO updateBudget(Long userId, Long budgetId, BudgetDTO budgetDTO);
    void deleteBudget(Long userId, Long budgetId);
    BudgetDTO getBudgetById(Long userId, Long budgetId);
    List<BudgetDTO> getBudgetsForUser(Long userId);
    BudgetStatusDTO getBudgetStatus(Long userId, LocalDate date);
    BudgetStatusDTO getCurrentBudgetStatus(Long userId);
}
