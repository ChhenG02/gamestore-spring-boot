package com.gamestore.categories.dto;

import com.gamestore.categories.entity.CategoryStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record CategoryResponse(
    UUID id,
    String name,
    String description,
    long productsCount,
    CategoryStatus status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}