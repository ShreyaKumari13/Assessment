package com.example.demo.service.impl;

import com.example.demo.domain.entity.User;
import com.example.demo.domain.enums.UserRole;
import com.example.demo.dto.request.LoginRequest;
import com.example.demo.dto.request.RefreshTokenRequest;
import com.example.demo.dto.request.UserCreateRequest;
import com.example.demo.dto.response.AuthResponse;
import com.example.demo.dto.response.UserResponse;
import com.example.demo.mapper.UserMapper;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtTokenProvider;
import com.example.demo.service.AuthService;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

/**
 * Implementation of AuthService providing authentication operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final UserService userService;
    private final UserMapper userMapper;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.debug("Attempting login for user: {}", request.getUsernameOrEmail());

        try {
            // Find user by username or email
            Optional<User> userOptional = userRepository.findByUsernameOrEmail(request.getUsernameOrEmail());
            if (userOptional.isEmpty()) {
                throw new BadCredentialsException("Invalid credentials");
            }

            User user = userOptional.get();

            // Check if user account is locked
            if (!user.isAccountNonLocked()) {
                throw new BadCredentialsException("Account is locked");
            }

            // Check if user account is active
            if (!user.isEnabled()) {
                throw new BadCredentialsException("Account is disabled");
            }

            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    user.getUsername(),
                    request.getPassword()
                )
            );

            // Generate tokens
            String accessToken = tokenProvider.generateAccessToken(authentication);
            String refreshToken = tokenProvider.generateRefreshToken(user);

            // Record successful login
            userService.recordSuccessfulLogin(user.getId());

            // Calculate expiration
            LocalDateTime expiresAt = tokenProvider.getExpirationDateFromToken(accessToken)
                    .toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            log.info("User logged in successfully: {}", user.getUsername());

            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(86400L) // 24 hours in seconds
                    .expiresAt(expiresAt)
                    .user(userMapper.toResponse(user))
                    .build();

        } catch (AuthenticationException ex) {
            // Record failed login attempt
            userRepository.findByUsernameOrEmail(request.getUsernameOrEmail())
                    .ifPresent(user -> userService.recordFailedLogin(user.getId()));
            
            log.warn("Failed login attempt for user: {}", request.getUsernameOrEmail());
            throw new BadCredentialsException("Invalid credentials");
        }
    }

    @Override
    @Transactional
    public UserResponse register(UserCreateRequest request) {
        log.debug("Registering new user: {}", request.getUsername());

        // If no role specified, default to CUSTOMER
        if (request.getRole() == null) {
            request.setRole(UserRole.CUSTOMER);
        }
        request.setActive(true);

        // Create user through UserService
        UserResponse userResponse = userService.createUser(request);

        log.info("User registered successfully: {} with role: {}", request.getUsername(), request.getRole());
        return userResponse;
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        log.debug("Refreshing access token");

        String refreshToken = request.getRefreshToken();

        // Validate refresh token
        if (!tokenProvider.validateToken(refreshToken) || !tokenProvider.isRefreshToken(refreshToken)) {
            throw new BadCredentialsException("Invalid refresh token");
        }

        // Get user from refresh token
        Long userId = tokenProvider.getUserIdFromToken(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        // Check if user is still active
        if (!user.isEnabled() || user.isDeleted()) {
            throw new BadCredentialsException("User account is disabled");
        }

        // Generate new access token
        String newAccessToken = tokenProvider.generateAccessToken(user);
        
        // Optionally generate new refresh token (for token rotation)
        String newRefreshToken = tokenProvider.generateRefreshToken(user);

        // Calculate expiration
        LocalDateTime expiresAt = tokenProvider.getExpirationDateFromToken(newAccessToken)
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        log.info("Access token refreshed for user: {}", user.getUsername());

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(86400L) // 24 hours in seconds
                .expiresAt(expiresAt)
                .user(userMapper.toResponse(user))
                .build();
    }

    @Override
    public void logout(String accessToken) {
        log.debug("Logging out user");
        
        // In a production system, you would typically:
        // 1. Add the token to a blacklist/cache with expiration
        // 2. Or store token revocation information in database
        // 3. Or use short-lived tokens with refresh token rotation
        
        // For this implementation, we'll just log the logout
        // The client should discard the tokens
        
        if (tokenProvider.validateToken(accessToken)) {
            String username = tokenProvider.getUsernameFromToken(accessToken);
            log.info("User logged out: {}", username);
        }
    }

    @Override
    public boolean validateToken(String token) {
        return tokenProvider.validateToken(token) && tokenProvider.isAccessToken(token);
    }

    @Override
    public Long getUserIdFromToken(String token) {
        if (validateToken(token)) {
            return tokenProvider.getUserIdFromToken(token);
        }
        return null;
    }
}
