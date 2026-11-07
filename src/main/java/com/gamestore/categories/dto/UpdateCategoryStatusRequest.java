package com.gamestore.categories.dto;

import com.gamestore.categories.entity.CategoryStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateCategoryStatusRequest(

    @NotNull(message = "Category status is required")
    CategoryStatus status

) {}