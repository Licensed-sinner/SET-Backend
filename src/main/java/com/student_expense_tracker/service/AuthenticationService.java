package com.student_expense_tracker.service;

import com.student_expense_tracker.dto.LoginRequest;
import com.student_expense_tracker.dto.LoginResponse;
import com.student_expense_tracker.dto.RegisterRequest;

/**
 * Service interface for authentication operations.
 */
public interface AuthenticationService {
    LoginResponse register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
    LoginResponse refreshToken(String refreshToken);
}
