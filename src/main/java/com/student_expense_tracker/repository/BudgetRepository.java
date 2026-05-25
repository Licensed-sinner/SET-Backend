package com.student_expense_tracker.repository;

import com.student_expense_tracker.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Budget entity operations.
 */
@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    Optional<Budget> findByIdAndUserId(Long id, Long userId);
    List<Budget> findByUserIdOrderByPeriodStartDesc(Long userId);
    List<Budget> findByUserIdAndActiveTrue(Long userId);
    
    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.active = true AND :date BETWEEN b.periodStart AND b.periodEnd")
    Optional<Budget> findActiveBudgetForDateAndUser(
        @Param("userId") Long userId,
        @Param("date") LocalDate date);
}
