package com.student_expense_tracker.util;

import com.student_expense_tracker.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Utility class for extracting user information from authentication context.
 */
@Component
public class UserContext {
    private final UserRepository userRepository;

    public UserContext(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Extract user ID from authentication principal (email).
     */
    public Long getUserIdFromAuth(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("No authentication context");
        }
        String email = authentication.getName();
        return userRepository.findByEmail(email)
            .map(user -> user.getId())
            .orElseThrow(() -> new IllegalStateException("User not found for email: " + email));
    }

    /**
     * Extract email from authentication.
     */
    public String getEmailFromAuth(Authentication authentication) {
        if (authentication == null) {
            throw new IllegalStateException("No authentication context");
        }
        return authentication.getName();
    }
}
