package com.student_expense_tracker.service;

import com.student_expense_tracker.dto.UserProfileDTO;

import java.util.List;

/**
 * Service interface for user operations.
 */
public interface UserService {
    UserProfileDTO getCurrentUser(String email);
    UserProfileDTO getUserProfile(String uuid);
    List<UserProfileDTO> getAllUsers();
    void deactivateUser(Long userId);
    void activateUser(Long userId);
}
