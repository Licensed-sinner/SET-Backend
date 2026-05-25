package com.student_expense_tracker.service.impl;

import com.student_expense_tracker.dto.LoginRequest;
import com.student_expense_tracker.dto.LoginResponse;
import com.student_expense_tracker.dto.RegisterRequest;
import com.student_expense_tracker.dto.UserProfileDTO;
import com.student_expense_tracker.entity.RefreshToken;
import com.student_expense_tracker.entity.Role;
import com.student_expense_tracker.entity.User;
import com.student_expense_tracker.exception.AuthenticationException;
import com.student_expense_tracker.exception.ResourceAlreadyExistsException;
import com.student_expense_tracker.exception.ResourceNotFoundException;
import com.student_expense_tracker.repository.RefreshTokenRepository;
import com.student_expense_tracker.repository.RoleRepository;
import com.student_expense_tracker.repository.UserRepository;
import com.student_expense_tracker.security.JwtTokenProvider;
import com.student_expense_tracker.service.AuthenticationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementation of AuthenticationService for handling user registration and login.
 */
@Slf4j
@Service
@Transactional
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthenticationServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public LoginResponse register(RegisterRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException("Email is already registered");
        }

        // Create new user
        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setActive(true);

        // Assign STUDENT role by default
        Role studentRole = roleRepository.findByName("STUDENT")
            .orElseThrow(() -> new ResourceNotFoundException("STUDENT role not found"));
        user.setRoles(new HashSet<>(Set.of(studentRole)));

        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {}", savedUser.getEmail());

        // Generate tokens
        String accessToken = jwtTokenProvider.generateTokenFromEmail(savedUser.getEmail());
        String refreshToken = jwtTokenProvider.generateRefreshToken(savedUser.getEmail());

        // Save refresh token
        RefreshToken refreshTokenEntity = new RefreshToken();
        refreshTokenEntity.setUser(savedUser);
        refreshTokenEntity.setToken(refreshToken);
        refreshTokenEntity.setExpiresAt(LocalDateTime.now().plusDays(7));
        refreshTokenRepository.save(refreshTokenEntity);

        return buildLoginResponse(accessToken, refreshToken, jwtTokenProvider.getTokenExpirationMs(), savedUser);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getEmail(),
                    request.getPassword()
                )
            );

            User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            if (!user.getActive()) {
                throw new AuthenticationException("User account is deactivated");
            }

            // Generate tokens
            String accessToken = jwtTokenProvider.generateToken(authentication);
            String refreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail());

            // Save refresh token
            RefreshToken refreshTokenEntity = new RefreshToken();
            refreshTokenEntity.setUser(user);
            refreshTokenEntity.setToken(refreshToken);
            refreshTokenEntity.setExpiresAt(LocalDateTime.now().plusDays(7));
            refreshTokenRepository.save(refreshTokenEntity);

            log.info("User logged in successfully: {}", user.getEmail());
            return buildLoginResponse(accessToken, refreshToken, jwtTokenProvider.getTokenExpirationMs(), user);

        } catch (BadCredentialsException ex) {
            throw new AuthenticationException("Invalid email or password");
        } catch (Exception ex) {
            log.error("Authentication failed: {}", ex.getMessage());
            throw new AuthenticationException("Authentication failed: " + ex.getMessage());
        }
    }

    @Override
    public LoginResponse refreshToken(String refreshTokenString) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenString)
            .orElseThrow(() -> new ResourceNotFoundException("Refresh token not found"));

        if (refreshToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new AuthenticationException("Refresh token has expired");
        }

        User user = refreshToken.getUser();
        String newAccessToken = jwtTokenProvider.generateTokenFromEmail(user.getEmail());
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail());

        // Update refresh token
        refreshToken.setToken(newRefreshToken);
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(7));
        refreshTokenRepository.save(refreshToken);

        return buildLoginResponse(newAccessToken, newRefreshToken, jwtTokenProvider.getTokenExpirationMs(), user);
    }

    private LoginResponse buildLoginResponse(String accessToken, String refreshToken, long expiresIn, User user) {
        UserProfileDTO userDTO = new UserProfileDTO();
        userDTO.setId(user.getId());
        userDTO.setUuid(user.getUuid());
        userDTO.setFullName(user.getFullName());
        userDTO.setEmail(user.getEmail());
        userDTO.setActive(user.getActive());
        userDTO.setRoles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()));
        userDTO.setCreatedAt(user.getCreatedAt());
        userDTO.setUpdatedAt(user.getUpdatedAt());

        LoginResponse response = new LoginResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setExpiresIn(expiresIn);
        response.setUser(userDTO);
        return response;
    }
}
