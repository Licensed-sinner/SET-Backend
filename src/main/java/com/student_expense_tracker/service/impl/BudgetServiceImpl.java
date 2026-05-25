package com.student_expense_tracker.service.impl;

import com.student_expense_tracker.dto.BudgetDTO;
import com.student_expense_tracker.dto.BudgetStatusDTO;
import com.student_expense_tracker.entity.Budget;
import com.student_expense_tracker.entity.User;
import com.student_expense_tracker.exception.InvalidBudgetException;
import com.student_expense_tracker.exception.ResourceNotFoundException;
import com.student_expense_tracker.repository.BudgetRepository;
import com.student_expense_tracker.repository.ExpenseRepository;
import com.student_expense_tracker.repository.UserRepository;
import com.student_expense_tracker.service.AuditLogService;
import com.student_expense_tracker.service.BudgetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of BudgetService.
 */
@Slf4j
@Service
@Transactional
public class BudgetServiceImpl implements BudgetService {
    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;
    private final AuditLogService auditLogService;

    public BudgetServiceImpl(
            BudgetRepository budgetRepository,
            UserRepository userRepository,
            ExpenseRepository expenseRepository,
            AuditLogService auditLogService) {
        this.budgetRepository = budgetRepository;
        this.userRepository = userRepository;
        this.expenseRepository = expenseRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    public BudgetDTO createBudget(Long userId, BudgetDTO budgetDTO) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Validate period dates
        if (budgetDTO.getPeriodEnd().isBefore(budgetDTO.getPeriodStart())) {
            throw new InvalidBudgetException("Period end must be after period start");
        }

        Budget budget = new Budget();
        budget.setUser(user);
        budget.setAmount(budgetDTO.getAmount());
        budget.setPeriodStart(budgetDTO.getPeriodStart());
        budget.setPeriodEnd(budgetDTO.getPeriodEnd());
        budget.setActive(true);

        Budget savedBudget = budgetRepository.save(budget);
        
        // Log action
        auditLogService.logAction(userId, "CREATE_BUDGET", "BUDGET", savedBudget.getId(), 
            "Amount: " + budgetDTO.getAmount());
        
        log.info("Budget created for user {}: {}", userId, savedBudget.getId());
        return convertToDTO(savedBudget);
    }

    @Override
    public BudgetDTO updateBudget(Long userId, Long budgetId, BudgetDTO budgetDTO) {
        Budget budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        // Validate period dates
        if (budgetDTO.getPeriodEnd().isBefore(budgetDTO.getPeriodStart())) {
            throw new InvalidBudgetException("Period end must be after period start");
        }

        budget.setAmount(budgetDTO.getAmount());
        budget.setPeriodStart(budgetDTO.getPeriodStart());
        budget.setPeriodEnd(budgetDTO.getPeriodEnd());
        budget.setActive(budgetDTO.getActive());

        Budget updatedBudget = budgetRepository.save(budget);
        
        // Log action
        auditLogService.logAction(userId, "UPDATE_BUDGET", "BUDGET", updatedBudget.getId(), 
            "Amount: " + budgetDTO.getAmount());
        
        log.info("Budget updated for user {}: {}", userId, updatedBudget.getId());
        return convertToDTO(updatedBudget);
    }

    @Override
    public void deleteBudget(Long userId, Long budgetId) {
        Budget budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        budgetRepository.delete(budget);
        
        // Log action
        auditLogService.logAction(userId, "DELETE_BUDGET", "BUDGET", budgetId, null);
        
        log.info("Budget deleted for user {}: {}", userId, budgetId);
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetDTO getBudgetById(Long userId, Long budgetId) {
        Budget budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));
        return convertToDTO(budget);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BudgetDTO> getBudgetsForUser(Long userId) {
        userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return budgetRepository.findByUserIdOrderByPeriodStartDesc(userId)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetStatusDTO getBudgetStatus(Long userId, LocalDate date) {
        userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Budget budget = budgetRepository.findActiveBudgetForDateAndUser(userId, date)
            .orElseThrow(() -> new ResourceNotFoundException("No active budget for the given date"));

        return calculateBudgetStatus(budget, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetStatusDTO getCurrentBudgetStatus(Long userId) {
        return getBudgetStatus(userId, LocalDate.now());
    }

    private BudgetStatusDTO calculateBudgetStatus(Budget budget, Long userId) {
        BigDecimal totalSpent = expenseRepository.sumExpensesByUserAndDateRange(
            userId, budget.getPeriodStart(), budget.getPeriodEnd());
        
        BigDecimal remainingAmount = budget.getAmount().subtract(totalSpent);
        double percentageUsed = budget.getAmount().doubleValue() > 0
            ? (totalSpent.doubleValue() / budget.getAmount().doubleValue()) * 100
            : 0;

        BudgetStatusDTO dto = new BudgetStatusDTO();
        dto.setBudgetId(budget.getId());
        dto.setBudgetAmount(budget.getAmount());
        dto.setPeriodStart(budget.getPeriodStart());
        dto.setPeriodEnd(budget.getPeriodEnd());
        dto.setTotalSpent(totalSpent);
        dto.setRemainingAmount(remainingAmount);
        dto.setPercentageUsed(percentageUsed);
        dto.setIsExceeded(totalSpent.compareTo(budget.getAmount()) > 0);
        return dto;
    }

    private BudgetDTO convertToDTO(Budget budget) {
        BudgetDTO dto = new BudgetDTO();
        dto.setId(budget.getId());
        dto.setAmount(budget.getAmount());
        dto.setPeriodStart(budget.getPeriodStart());
        dto.setPeriodEnd(budget.getPeriodEnd());
        dto.setActive(budget.getActive());
        dto.setCreatedAt(budget.getCreatedAt());
        dto.setUpdatedAt(budget.getUpdatedAt());
        return dto;
    }
}
