package com.gamestore.products.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.gamestore.products.entity.ProductStatus;

public record ProductResponse(
    UUID id,
    UUID categoryId,
    String categoryName,
    String name,
    String sku,
    String description,
    BigDecimal sellingPrice,
    String imageUrl,
    ProductStatus status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}