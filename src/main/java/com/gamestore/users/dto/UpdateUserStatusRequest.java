package com.gamestore.users.dto;

import com.gamestore.users.entity.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(

    @NotNull(message = "Status is required")
    UserStatus status

) {}