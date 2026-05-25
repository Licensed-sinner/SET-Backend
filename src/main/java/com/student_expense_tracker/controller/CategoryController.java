package com.student_expense_tracker.controller;

import com.student_expense_tracker.dto.CategoryDTO;
import com.student_expense_tracker.service.CategoryService;
import com.student_expense_tracker.util.UserContext;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for category endpoints.
 */
@Slf4j
@RestController
@RequestMapping("/v1/categories")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CategoryController {
    private final CategoryService categoryService;
    private final UserContext userContext;

    public CategoryController(CategoryService categoryService, UserContext userContext) {
        this.categoryService = categoryService;
        this.userContext = userContext;
    }

    @PostMapping
    public ResponseEntity<CategoryDTO> createCategory(
            @Valid @RequestBody CategoryDTO categoryDTO,
            Authentication authentication) {
        log.info("Create category request from: {}", authentication.getName());
        Long userId = extractUserIdFromAuth(authentication);
        CategoryDTO created = categoryService.createCategory(userId, categoryDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{categoryId}")
    public ResponseEntity<CategoryDTO> updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryDTO categoryDTO,
            Authentication authentication) {
        log.info("Update category request: {}", categoryId);
        Long userId = extractUserIdFromAuth(authentication);
        CategoryDTO updated = categoryService.updateCategory(userId, categoryId, categoryDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long categoryId,
            Authentication authentication) {
        log.info("Delete category request: {}", categoryId);
        Long userId = extractUserIdFromAuth(authentication);
        categoryService.deleteCategory(userId, categoryId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<CategoryDTO>> getCategories(Authentication authentication) {
        log.info("Get categories request from: {}", authentication.getName());
        Long userId = extractUserIdFromAuth(authentication);
        List<CategoryDTO> categories = categoryService.getCategoriesForUser(userId);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoryDTO> getCategoryById(
            @PathVariable Long categoryId,
            Authentication authentication) {
        log.info("Get category request: {}", categoryId);
        Long userId = extractUserIdFromAuth(authentication);
        CategoryDTO category = categoryService.getCategoryById(userId, categoryId);
        return ResponseEntity.ok(category);
    }

    private Long extractUserIdFromAuth(Authentication authentication) {
        return userContext.getUserIdFromAuth(authentication);
    }
}
