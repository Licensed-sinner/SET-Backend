package com.student_expense_tracker.controller;

import com.student_expense_tracker.dto.BudgetDTO;
import com.student_expense_tracker.dto.BudgetStatusDTO;
import com.student_expense_tracker.service.BudgetService;
import com.student_expense_tracker.util.UserContext;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for budget endpoints.
 */
@Slf4j
@RestController
@RequestMapping("/v1/budgets")
@CrossOrigin(origins = "*", maxAge = 3600)
public class BudgetController {
    private final BudgetService budgetService;
    private final UserContext userContext;

    public BudgetController(BudgetService budgetService, UserContext userContext) {
        this.budgetService = budgetService;
        this.userContext = userContext;
    }

    @PostMapping
    public ResponseEntity<BudgetDTO> createBudget(
            @Valid @RequestBody BudgetDTO budgetDTO,
            Authentication authentication) {
        log.info("Create budget request from: {}", authentication.getName());
        Long userId = userContext.getUserIdFromAuth(authentication);
        BudgetDTO created = budgetService.createBudget(userId, budgetDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{budgetId}")
    public ResponseEntity<BudgetDTO> updateBudget(
            @PathVariable Long budgetId,
            @Valid @RequestBody BudgetDTO budgetDTO,
            Authentication authentication) {
        log.info("Update budget request: {}", budgetId);
        Long userId = userContext.getUserIdFromAuth(authentication);
        BudgetDTO updated = budgetService.updateBudget(userId, budgetId, budgetDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{budgetId}")
    public ResponseEntity<Void> deleteBudget(
            @PathVariable Long budgetId,
            Authentication authentication) {
        log.info("Delete budget request: {}", budgetId);
        Long userId = userContext.getUserIdFromAuth(authentication);
        budgetService.deleteBudget(userId, budgetId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<BudgetDTO>> getBudgets(Authentication authentication) {
        log.info("Get budgets request from: {}", authentication.getName());
        Long userId = userContext.getUserIdFromAuth(authentication);
        List<BudgetDTO> budgets = budgetService.getBudgetsForUser(userId);
        return ResponseEntity.ok(budgets);
    }

    @GetMapping("/{budgetId}")
    public ResponseEntity<BudgetDTO> getBudgetById(
            @PathVariable Long budgetId,
            Authentication authentication) {
        log.info("Get budget request: {}", budgetId);
        Long userId = userContext.getUserIdFromAuth(authentication);
        BudgetDTO budget = budgetService.getBudgetById(userId, budgetId);
        return ResponseEntity.ok(budget);
    }

    @GetMapping("/status/current")
    public ResponseEntity<BudgetStatusDTO> getCurrentBudgetStatus(Authentication authentication) {
        log.info("Get current budget status request from: {}", authentication.getName());
        Long userId = userContext.getUserIdFromAuth(authentication);
        BudgetStatusDTO status = budgetService.getCurrentBudgetStatus(userId);
        return ResponseEntity.ok(status);
    }

    @GetMapping("/status")
    public ResponseEntity<BudgetStatusDTO> getBudgetStatusForDate(
            @RequestParam LocalDate date,
            Authentication authentication) {
        log.info("Get budget status for date request: {}", date);
        Long userId = userContext.getUserIdFromAuth(authentication);
        BudgetStatusDTO status = budgetService.getBudgetStatus(userId, date);
        return ResponseEntity.ok(status);
    }
}
