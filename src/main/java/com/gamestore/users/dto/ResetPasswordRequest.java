package com.gamestore.users.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72)
    String password

) {}