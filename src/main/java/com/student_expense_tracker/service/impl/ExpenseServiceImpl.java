package com.student_expense_tracker.service.impl;

import com.student_expense_tracker.dto.ExpenseDTO;
import com.student_expense_tracker.entity.Category;
import com.student_expense_tracker.entity.Expense;
import com.student_expense_tracker.entity.User;
import com.student_expense_tracker.exception.ResourceNotFoundException;
import com.student_expense_tracker.exception.UnauthorizedException;
import com.student_expense_tracker.repository.CategoryRepository;
import com.student_expense_tracker.repository.ExpenseRepository;
import com.student_expense_tracker.repository.UserRepository;
import com.student_expense_tracker.service.AuditLogService;
import com.student_expense_tracker.service.ExpenseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of ExpenseService.
 */
@Slf4j
@Service
@Transactional
public class ExpenseServiceImpl implements ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final AuditLogService auditLogService;

    public ExpenseServiceImpl(
            ExpenseRepository expenseRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            AuditLogService auditLogService) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    public ExpenseDTO createExpense(Long userId, ExpenseDTO expenseDTO) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Category category = categoryRepository.findById(expenseDTO.getCategoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // Check if user has access to the category
        if (!category.getIsDefault() && !category.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You do not have access to this category");
        }

        Expense expense = new Expense();
        expense.setUser(user);
        expense.setCategory(category);
        expense.setAmount(expenseDTO.getAmount());
        expense.setCurrency(expenseDTO.getCurrency());
        expense.setExpenseDate(expenseDTO.getExpenseDate());
        expense.setDescription(expenseDTO.getDescription());
        expense.setIsDeleted(false);

        Expense savedExpense = expenseRepository.save(expense);
        
        // Log action
        auditLogService.logAction(userId, "CREATE_EXPENSE", "EXPENSE", savedExpense.getId(), 
            "Amount: " + expenseDTO.getAmount() + ", Category: " + category.getName());
        
        log.info("Expense created for user {}: {}", userId, savedExpense.getId());
        return convertToDTO(savedExpense);
    }

    @Override
    public ExpenseDTO updateExpense(Long userId, Long expenseId, ExpenseDTO expenseDTO) {
        Expense expense = expenseRepository.findByIdAndUserId(expenseId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        Category category = categoryRepository.findById(expenseDTO.getCategoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // Check if user has access to the category
        if (!category.getIsDefault() && !category.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You do not have access to this category");
        }

        expense.setCategory(category);
        expense.setAmount(expenseDTO.getAmount());
        expense.setCurrency(expenseDTO.getCurrency());
        expense.setExpenseDate(expenseDTO.getExpenseDate());
        expense.setDescription(expenseDTO.getDescription());

        Expense updatedExpense = expenseRepository.save(expense);
        
        // Log action
        auditLogService.logAction(userId, "UPDATE_EXPENSE", "EXPENSE", updatedExpense.getId(), 
            "Amount: " + expenseDTO.getAmount() + ", Category: " + category.getName());
        
        log.info("Expense updated for user {}: {}", userId, updatedExpense.getId());
        return convertToDTO(updatedExpense);
    }

    @Override
    public void deleteExpense(Long userId, Long expenseId) {
        Expense expense = expenseRepository.findByIdAndUserId(expenseId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        // Soft delete
        expense.setIsDeleted(true);
        expenseRepository.save(expense);
        
        // Log action
        auditLogService.logAction(userId, "DELETE_EXPENSE", "EXPENSE", expenseId, null);
        
        log.info("Expense deleted (soft) for user {}: {}", userId, expenseId);
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseDTO getExpenseById(Long userId, Long expenseId) {
        Expense expense = expenseRepository.findByIdAndUserId(expenseId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        return convertToDTO(expense);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseDTO> getExpensesForUser(Long userId) {
        userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return expenseRepository.findByUserIdAndIsDeletedFalseOrderByExpenseDateDesc(userId)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseDTO> getExpensesByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return expenseRepository.findByUserIdAndExpenseDateBetweenAndIsDeletedFalseOrderByExpenseDateDesc(
            userId, startDate, endDate)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseDTO> getExpensesByCategory(Long userId, Long categoryId) {
        userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        categoryRepository.findById(categoryId)
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        
        return expenseRepository.findByUserIdAndCategoryIdAndIsDeletedFalseOrderByExpenseDateDesc(userId, categoryId)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    private ExpenseDTO convertToDTO(Expense expense) {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setId(expense.getId());
        dto.setCategoryId(expense.getCategory().getId());
        dto.setAmount(expense.getAmount());
        dto.setCurrency(expense.getCurrency());
        dto.setExpenseDate(expense.getExpenseDate());
        dto.setDescription(expense.getDescription());
        dto.setCreatedAt(expense.getCreatedAt());
        dto.setUpdatedAt(expense.getUpdatedAt());
        return dto;
    }
}
