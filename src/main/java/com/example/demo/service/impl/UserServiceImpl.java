package com.example.demo.service.impl;

import com.example.demo.domain.entity.User;
import com.example.demo.domain.enums.UserRole;
import com.example.demo.dto.request.UserCreateRequest;
import com.example.demo.dto.response.UserResponse;
import com.example.demo.mapper.UserMapper;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of UserService providing user management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        log.debug("Creating new user with username: {}", request.getUsername());

        // Validate unique constraints
        if (existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + request.getUsername());
        }
        if (existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + request.getEmail());
        }

        // Create user entity
        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Save user
        User savedUser = userRepository.save(user);
        log.info("Created new user with ID: {} and username: {}", savedUser.getId(), savedUser.getUsername());

        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long userId, UserCreateRequest request) {
        log.debug("Updating user with ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        // Check unique constraints (excluding current user)
        if (!user.getUsername().equals(request.getUsername()) && existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + request.getUsername());
        }
        if (!user.getEmail().equals(request.getEmail()) && existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + request.getEmail());
        }

        // Update user
        userMapper.updateEntity(user, request);
        User savedUser = userRepository.save(user);

        log.info("Updated user with ID: {}", savedUser.getId());
        return userMapper.toResponse(savedUser);
    }

    @Override
    public Optional<UserResponse> getUserById(Long userId) {
        return userRepository.findById(userId)
                .map(userMapper::toResponse);
    }

    @Override
    public Optional<UserResponse> getUserByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .map(userMapper::toResponse);
    }

    @Override
    public Optional<UserResponse> getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .map(userMapper::toResponse);
    }

    @Override
    public Optional<User> getUserByUsernameOrEmail(String identifier) {
        return userRepository.findByUsernameOrEmail(identifier);
    }

    @Override
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAllActive(pageable)
                .map(userMapper::toResponse);
    }

    @Override
    public Page<UserResponse> searchUsers(String searchTerm, Pageable pageable) {
        return userRepository.searchUsers(searchTerm, pageable)
                .map(userMapper::toResponse);
    }

    @Override
    public List<UserResponse> getUsersByRole(UserRole role) {
        return userRepository.findActiveUsersByRole(role)
                .stream()
                .map(userMapper::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<UserResponse> getAvailableAgents() {
        return userRepository.findAvailableAgents(UserRole.AGENT)
                .stream()
                .map(userMapper::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    @Transactional
    public void activateUser(Long userId) {
        log.debug("Activating user with ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        user.setActive(true);
        userRepository.save(user);
        log.info("Activated user with ID: {}", userId);
    }

    @Override
    @Transactional
    public void deactivateUser(Long userId) {
        log.debug("Deactivating user with ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        user.setActive(false);
        userRepository.save(user);
        log.info("Deactivated user with ID: {}", userId);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        log.debug("Soft deleting user with ID: {}", userId);
        userRepository.softDelete(userId, LocalDateTime.now());
        log.info("Soft deleted user with ID: {}", userId);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username).isPresent();
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email).isPresent();
    }

    @Override
    @Transactional
    public void recordSuccessfulLogin(Long userId) {
        userRepository.updateLastLogin(userId, LocalDateTime.now());
        log.debug("Recorded successful login for user ID: {}", userId);
    }

    @Override
    @Transactional
    public void recordFailedLogin(Long userId) {
        userRepository.incrementFailedLoginAttempts(userId);
        
        // Check if user should be locked
        User user = userRepository.findById(userId).orElse(null);
        if (user != null && user.getFailedLoginAttempts() >= 5) {
            userRepository.lockUser(userId, LocalDateTime.now().plusMinutes(30));
            log.warn("Locked user account due to failed login attempts. User ID: {}", userId);
        }
        
        log.debug("Recorded failed login for user ID: {}", userId);
    }

    @Override
    @Transactional
    public void unlockUser(Long userId) {
        log.debug("Unlocking user with ID: {}", userId);
        userRepository.unlockUser(userId);
        log.info("Unlocked user with ID: {}", userId);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String newPassword) {
        log.debug("Changing password for user with ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("Changed password for user with ID: {}", userId);
    }

    @Override
    @Transactional
    public void verifyEmail(Long userId) {
        log.debug("Verifying email for user with ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        user.setEmailVerified(true);
        userRepository.save(user);
        log.info("Verified email for user with ID: {}", userId);
    }

    @Override
    public UserStatistics getUserStatistics() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countActiveUsersByRole(UserRole.CUSTOMER) + 
                          userRepository.countActiveUsersByRole(UserRole.AGENT) + 
                          userRepository.countActiveUsersByRole(UserRole.ADMIN);
        long customers = userRepository.countActiveUsersByRole(UserRole.CUSTOMER);
        long agents = userRepository.countActiveUsersByRole(UserRole.AGENT);
        long admins = userRepository.countActiveUsersByRole(UserRole.ADMIN);

        return new UserStatistics(totalUsers, activeUsers, customers, agents, admins);
    }
}
