package com.student_expense_tracker.service.impl;

import com.student_expense_tracker.dto.CategoryDTO;
import com.student_expense_tracker.entity.Category;
import com.student_expense_tracker.entity.User;
import com.student_expense_tracker.exception.ResourceAlreadyExistsException;
import com.student_expense_tracker.exception.ResourceNotFoundException;
import com.student_expense_tracker.exception.UnauthorizedException;
import com.student_expense_tracker.repository.CategoryRepository;
import com.student_expense_tracker.repository.UserRepository;
import com.student_expense_tracker.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Implementation of CategoryService.
 */
@Slf4j
@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Override
    public CategoryDTO createCategory(Long userId, CategoryDTO categoryDTO) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Check if category name already exists for this user
        if (categoryRepository.existsByNameAndUserId(categoryDTO.getName(), userId)) {
            throw new ResourceAlreadyExistsException("Category with name '" + categoryDTO.getName() + "' already exists");
        }

        Category category = new Category();
        category.setUser(user);
        category.setName(categoryDTO.getName());
        category.setDescription(categoryDTO.getDescription());
        category.setIsDefault(false);

        Category savedCategory = categoryRepository.save(category);
        log.info("Category created for user {}: {}", userId, savedCategory.getName());
        return convertToDTO(savedCategory);
    }

    @Override
    public CategoryDTO updateCategory(Long userId, Long categoryId, CategoryDTO categoryDTO) {
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // Check if new name already exists (if changed)
        if (!category.getName().equals(categoryDTO.getName()) &&
            categoryRepository.existsByNameAndUserId(categoryDTO.getName(), userId)) {
            throw new ResourceAlreadyExistsException("Category with name '" + categoryDTO.getName() + "' already exists");
        }

        category.setName(categoryDTO.getName());
        category.setDescription(categoryDTO.getDescription());

        Category updatedCategory = categoryRepository.save(category);
        log.info("Category updated for user {}: {}", userId, updatedCategory.getName());
        return convertToDTO(updatedCategory);
    }

    @Override
    public void deleteCategory(Long userId, Long categoryId) {
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (category.getIsDefault()) {
            throw new UnauthorizedException("Cannot delete default categories");
        }

        categoryRepository.delete(category);
        log.info("Category deleted for user {}: {}", userId, categoryId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> getCategoriesForUser(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Get user's custom categories
        List<Category> userCategories = categoryRepository.findByUserIdOrderByNameAsc(userId);
        
        // Get default categories
        List<Category> defaultCategories = categoryRepository.findByIsDefaultTrue();

        // Combine and convert to DTOs
        return Stream.concat(userCategories.stream(), defaultCategories.stream())
            .map(this::convertToDTO)
            .sorted((a, b) -> a.getName().compareTo(b.getName()))
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryDTO getCategoryById(Long userId, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // Check if user has access to this category (owner or default category)
        if (!category.getIsDefault() && (category.getUser() == null || !category.getUser().getId().equals(userId))) {
            throw new UnauthorizedException("You do not have access to this category");
        }

        return convertToDTO(category);
    }

    private CategoryDTO convertToDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        dto.setIsDefault(category.getIsDefault());
        dto.setCreatedAt(category.getCreatedAt());
        dto.setUpdatedAt(category.getUpdatedAt());
        return dto;
    }
}
