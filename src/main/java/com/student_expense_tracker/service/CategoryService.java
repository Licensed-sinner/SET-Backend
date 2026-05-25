package com.student_expense_tracker.service;

import com.student_expense_tracker.dto.CategoryDTO;

import java.util.List;

/**
 * Service interface for category operations.
 */
public interface CategoryService {
    CategoryDTO createCategory(Long userId, CategoryDTO categoryDTO);
    CategoryDTO updateCategory(Long userId, Long categoryId, CategoryDTO categoryDTO);
    void deleteCategory(Long userId, Long categoryId);
    List<CategoryDTO> getCategoriesForUser(Long userId);
    CategoryDTO getCategoryById(Long userId, Long categoryId);
}
