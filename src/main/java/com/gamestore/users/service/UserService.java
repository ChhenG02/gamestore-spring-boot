
package com.gamestore.users.service;

import com.gamestore.users.dto.*;
import com.gamestore.users.entity.*;
import com.gamestore.users.repository.UserRepository;

import com.gamestore.common.exception.DuplicateResourceException;
import com.gamestore.common.exception.ConflictException;
import com.gamestore.common.exception.ResourceNotFoundException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ==========================================
    // GET ALL CASHIERS
    // ==========================================

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {

        return userRepository.findByRole(UserRole.CASHIER)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    // ==========================================
    // GET CASHIER BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public UserResponse findById(UUID id) {

        User user = getCashier(id);

        return toResponse(user);
    }

    // ==========================================
    // CREATE CASHIER
    // ==========================================

    public UserResponse createCashier(
        CreateCashierRequest request
    ) {

        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                "Email already exists"
            );
        }

        User user = new User(
            request.fullName().trim(),
            email,
            passwordEncoder.encode(request.password()),
            UserRole.CASHIER,
            UserStatus.ACTIVE
        );

        User savedUser = userRepository.save(user);

        return toResponse(savedUser);
    }

    // ==========================================
    // UPDATE CASHIER
    // ==========================================

    public UserResponse update(
        UUID id,
        UpdateUserRequest request
    ) {

        User user = getCashier(id);

        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateResourceException(
                "Email already exists"
            );
        }

        user.setFullName(request.fullName().trim());
        user.setEmail(email);

        User updatedUser = userRepository.save(user);

        return toResponse(updatedUser);
    }

    // ==========================================
    // UPDATE CASHIER STATUS
    // ==========================================

    public UserResponse updateStatus(
        UUID id,
        UpdateUserStatusRequest request
    ) {
        User user = getCashier(id);

        if (user.getStatus() == request.status()) {
            throw new ConflictException(
                "Cashier is already " +
                    request.status().name().toLowerCase() + "."
            );
        }

        user.setStatus(request.status());

        User updatedUser = userRepository.save(user);

        return toResponse(updatedUser);
    }
    // ==========================================
    // RESET CASHIER PASSWORD
    // ==========================================

    public void resetPassword(
        UUID id,
        ResetPasswordRequest request
    ) {

        User user = getCashier(id);

        user.setPasswordHash(
            passwordEncoder.encode(request.password())
        );

        userRepository.save(user);
    }

    // ==========================================
    // FIND USER
    // ==========================================

    private User getUser(UUID id) {

        return userRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "User not found"
                )
            );
    }

    // ==========================================
    // ONLY ALLOW CASHIER MANAGEMENT
    // ==========================================

    private User getCashier(UUID id) {

        User user = getUser(id);

        if (user.getRole() != UserRole.CASHIER) {
            throw new ResourceNotFoundException(
                "Cashier not found"
            );
        }

        return user;
    }

    // ==========================================
    // NORMALIZE EMAIL
    // ==========================================

    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }

    // ==========================================
    // ENTITY TO RESPONSE DTO
    // ==========================================

    private UserResponse toResponse(User user) {

        return new UserResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getRole(),
            user.getStatus(),
            user.getCreatedAt()
        );
    }
}
