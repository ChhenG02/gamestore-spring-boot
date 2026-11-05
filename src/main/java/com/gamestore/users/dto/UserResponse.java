package com.gamestore.users.dto;

import com.gamestore.users.entity.UserRole;
import com.gamestore.users.entity.UserStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String fullName,
    String email,
    UserRole role,
    UserStatus status,
    LocalDateTime createdAt
) {}