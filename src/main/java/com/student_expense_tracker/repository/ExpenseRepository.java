package com.student_expense_tracker.repository;

import com.student_expense_tracker.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Expense entity operations.
 */
@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    Optional<Expense> findByIdAndUserId(Long id, Long userId);
    List<Expense> findByUserIdAndIsDeletedFalseOrderByExpenseDateDesc(Long userId);
    List<Expense> findByUserIdAndExpenseDateBetweenAndIsDeletedFalseOrderByExpenseDateDesc(
        Long userId, LocalDate startDate, LocalDate endDate);
    List<Expense> findByUserIdAndCategoryIdAndIsDeletedFalseOrderByExpenseDateDesc(
        Long userId, Long categoryId);
    
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user.id = :userId AND e.isDeleted = false AND e.expenseDate BETWEEN :startDate AND :endDate")
    BigDecimal sumExpensesByUserAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);
    
    @Query("SELECT e.category.name AS categoryName, SUM(e.amount) AS totalAmount FROM Expense e WHERE e.user.id = :userId AND e.isDeleted = false AND e.expenseDate BETWEEN :startDate AND :endDate GROUP BY e.category.id, e.category.name")
    List<Object[]> getCategoryBreakdown(
        @Param("userId") Long userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COUNT(e) FROM Expense e WHERE e.user.id = :userId AND e.isDeleted = false AND e.expenseDate BETWEEN :startDate AND :endDate")
    Long countExpensesByUserAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);
}
