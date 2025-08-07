package com.example.demo.service;

import com.example.demo.dto.request.LoginRequest;
import com.example.demo.dto.request.RefreshTokenRequest;
import com.example.demo.dto.request.UserCreateRequest;
import com.example.demo.dto.response.AuthResponse;
import com.example.demo.dto.response.UserResponse;

/**
 * Service interface for authentication operations.
 * Provides business logic for login, registration, and token management.
 */
public interface AuthService {

    /**
     * Authenticate user and generate tokens
     */
    AuthResponse login(LoginRequest request);

    /**
     * Register a new customer user
     */
    UserResponse register(UserCreateRequest request);

    /**
     * Refresh access token using refresh token
     */
    AuthResponse refreshToken(RefreshTokenRequest request);

    /**
     * Logout user (invalidate tokens)
     */
    void logout(String accessToken);

    /**
     * Validate access token
     */
    boolean validateToken(String token);

    /**
     * Get user ID from token
     */
    Long getUserIdFromToken(String token);
}
