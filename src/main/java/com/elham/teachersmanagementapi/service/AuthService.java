package com.elham.teachersmanagementapi.service;

import com.elham.teachersmanagementapi.api.dto.AuthResponse;
import com.elham.teachersmanagementapi.api.dto.LoginRequest;
import com.elham.teachersmanagementapi.api.dto.RefreshTokenRequest;
import com.elham.teachersmanagementapi.api.dto.RegisterRequest;
import com.elham.teachersmanagementapi.api.dto.UserResponse;
import com.elham.teachersmanagementapi.domain.entity.RefreshToken;
import com.elham.teachersmanagementapi.domain.entity.User;
import com.elham.teachersmanagementapi.domain.enums.UserRole;
import com.elham.teachersmanagementapi.exception.ConflictException;
import com.elham.teachersmanagementapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email is already registered: " + request.email());
        }

        User user = new User();
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setRole(UserRole.TEACHER);

        User saved = userRepository.save(user);
        return buildAuthResponse(saved);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository
                .findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        return buildAuthResponse(user);
    }

    /**
     * Validates refresh token, rotates it (old revoked, new issued),
     * and returns a new access + refresh pair.
     */
    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken existing = refreshTokenService.validateUsableToken(request.refreshToken());
        User user = existing.getUser();

        // Rotation: invalidate old refresh token so it cannot be reused
        refreshTokenService.revoke(existing);

        return buildAuthResponse(user);
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenService.revokeByRawToken(request.refreshToken());
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("User not found"));
        return toUserResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtService.generateToken(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);
        long expiresInSeconds = jwtService.getExpirationMs() / 1000;
        return AuthResponse.of(accessToken, refreshToken, expiresInSeconds, toUserResponse(user));
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole(), user.getPhotoUrl());
    }
}
