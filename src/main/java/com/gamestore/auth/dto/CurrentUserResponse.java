package com.gamestore.auth.dto;

import com.gamestore.users.entity.UserRole;
import com.gamestore.users.entity.UserStatus;

import java.util.UUID;

public record CurrentUserResponse(
    UUID id,
    String fullName,
    String email,
    UserRole role,
    UserStatus status
) {}