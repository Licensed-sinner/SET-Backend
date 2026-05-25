package com.student_expense_tracker.service;

import com.student_expense_tracker.dto.ExpenseDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for expense operations.
 */
public interface ExpenseService {
    ExpenseDTO createExpense(Long userId, ExpenseDTO expenseDTO);
    ExpenseDTO updateExpense(Long userId, Long expenseId, ExpenseDTO expenseDTO);
    void deleteExpense(Long userId, Long expenseId);
    ExpenseDTO getExpenseById(Long userId, Long expenseId);
    List<ExpenseDTO> getExpensesForUser(Long userId);
    List<ExpenseDTO> getExpensesByDateRange(Long userId, LocalDate startDate, LocalDate endDate);
    List<ExpenseDTO> getExpensesByCategory(Long userId, Long categoryId);
}
