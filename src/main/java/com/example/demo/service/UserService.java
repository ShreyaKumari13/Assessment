package com.example.demo.service;

import com.example.demo.domain.entity.User;
import com.example.demo.domain.enums.UserRole;
import com.example.demo.dto.request.UserCreateRequest;
import com.example.demo.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for User management operations.
 * Provides business logic for user creation, authentication, and management.
 */
public interface UserService {

    /**
     * Create a new user
     */
    UserResponse createUser(UserCreateRequest request);

    /**
     * Update an existing user
     */
    UserResponse updateUser(Long userId, UserCreateRequest request);

    /**
     * Get user by ID
     */
    Optional<UserResponse> getUserById(Long userId);

    /**
     * Get user by username
     */
    Optional<UserResponse> getUserByUsername(String username);

    /**
     * Get user by email
     */
    Optional<UserResponse> getUserByEmail(String email);

    /**
     * Get user by username or email
     */
    Optional<User> getUserByUsernameOrEmail(String identifier);

    /**
     * Get all users with pagination
     */
    Page<UserResponse> getAllUsers(Pageable pageable);

    /**
     * Search users by keyword
     */
    Page<UserResponse> searchUsers(String searchTerm, Pageable pageable);

    /**
     * Get users by role
     */
    List<UserResponse> getUsersByRole(UserRole role);

    /**
     * Get available agents for ticket assignment
     */
    List<UserResponse> getAvailableAgents();

    /**
     * Activate user account
     */
    void activateUser(Long userId);

    /**
     * Deactivate user account
     */
    void deactivateUser(Long userId);

    /**
     * Soft delete user
     */
    void deleteUser(Long userId);

    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Record successful login
     */
    void recordSuccessfulLogin(Long userId);

    /**
     * Record failed login attempt
     */
    void recordFailedLogin(Long userId);

    /**
     * Unlock user account
     */
    void unlockUser(Long userId);

    /**
     * Change user password
     */
    void changePassword(Long userId, String newPassword);

    /**
     * Verify user email
     */
    void verifyEmail(Long userId);

    /**
     * Get user statistics
     */
    UserStatistics getUserStatistics();

    /**
     * Inner class for user statistics
     */
    class UserStatistics {
        private final long totalUsers;
        private final long activeUsers;
        private final long customers;
        private final long agents;
        private final long admins;

        public UserStatistics(long totalUsers, long activeUsers, long customers, long agents, long admins) {
            this.totalUsers = totalUsers;
            this.activeUsers = activeUsers;
            this.customers = customers;
            this.agents = agents;
            this.admins = admins;
        }

        // Getters
        public long getTotalUsers() { return totalUsers; }
        public long getActiveUsers() { return activeUsers; }
        public long getCustomers() { return customers; }
        public long getAgents() { return agents; }
        public long getAdmins() { return admins; }
    }
}
