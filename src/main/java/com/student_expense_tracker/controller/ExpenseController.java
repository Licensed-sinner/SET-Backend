package com.student_expense_tracker.controller;

import com.student_expense_tracker.dto.ExpenseDTO;
import com.student_expense_tracker.service.ExpenseService;
import com.student_expense_tracker.util.UserContext;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for expense endpoints.
 */
@Slf4j
@RestController
@RequestMapping("/v1/expenses")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ExpenseController {
    private final ExpenseService expenseService;
    private final UserContext userContext;

    public ExpenseController(ExpenseService expenseService, UserContext userContext) {
        this.expenseService = expenseService;
        this.userContext = userContext;
    }

    @PostMapping
    public ResponseEntity<ExpenseDTO> createExpense(
            @Valid @RequestBody ExpenseDTO expenseDTO,
            Authentication authentication) {
        log.info("Create expense request from: {}", authentication.getName());
        Long userId = userContext.getUserIdFromAuth(authentication);
        ExpenseDTO created = expenseService.createExpense(userId, expenseDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{expenseId}")
    public ResponseEntity<ExpenseDTO> updateExpense(
            @PathVariable Long expenseId,
            @Valid @RequestBody ExpenseDTO expenseDTO,
            Authentication authentication) {
        log.info("Update expense request: {}", expenseId);
        Long userId = userContext.getUserIdFromAuth(authentication);
        ExpenseDTO updated = expenseService.updateExpense(userId, expenseId, expenseDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Void> deleteExpense(
            @PathVariable Long expenseId,
            Authentication authentication) {
        log.info("Delete expense request: {}", expenseId);
        Long userId = userContext.getUserIdFromAuth(authentication);
        expenseService.deleteExpense(userId, expenseId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<ExpenseDTO>> getExpenses(Authentication authentication) {
        log.info("Get expenses request from: {}", authentication.getName());
        Long userId = userContext.getUserIdFromAuth(authentication);
        List<ExpenseDTO> expenses = expenseService.getExpensesForUser(userId);
        return ResponseEntity.ok(expenses);
    }

    @GetMapping("/{expenseId}")
    public ResponseEntity<ExpenseDTO> getExpenseById(
            @PathVariable Long expenseId,
            Authentication authentication) {
        log.info("Get expense request: {}", expenseId);
        Long userId = userContext.getUserIdFromAuth(authentication);
        ExpenseDTO expense = expenseService.getExpenseById(userId, expenseId);
        return ResponseEntity.ok(expense);
    }

    @GetMapping("/by-date-range")
    public ResponseEntity<List<ExpenseDTO>> getExpensesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Authentication authentication) {
        log.info("Get expenses by date range request: {} to {}", startDate, endDate);
        Long userId = userContext.getUserIdFromAuth(authentication);
        List<ExpenseDTO> expenses = expenseService.getExpensesByDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(expenses);
    }

    @GetMapping("/by-category/{categoryId}")
    public ResponseEntity<List<ExpenseDTO>> getExpensesByCategory(
            @PathVariable Long categoryId,
            Authentication authentication) {
        log.info("Get expenses by category request: {}", categoryId);
        Long userId = userContext.getUserIdFromAuth(authentication);
        List<ExpenseDTO> expenses = expenseService.getExpensesByCategory(userId, categoryId);
        return ResponseEntity.ok(expenses);
    }
}
