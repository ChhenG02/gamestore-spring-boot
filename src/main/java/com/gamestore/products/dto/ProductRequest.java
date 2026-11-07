package com.gamestore.products.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductRequest(

    @NotNull(message = "Category is required.")
    UUID categoryId,

    @NotBlank(message = "Product name is required.")
    @Size(max = 200, message = "Product name cannot exceed 200 characters.")
    String name,

    @NotBlank(message = "SKU is required.")
    @Size(max = 50, message = "SKU cannot exceed 50 characters.")
    String sku,

    @Size(max = 2000, message = "Description cannot exceed 2000 characters.")
    String description,

    @NotNull(message = "Selling price is required.")
    @DecimalMin(value = "0.00", message = "Selling price cannot be negative.")
    BigDecimal sellingPrice,

    @Size(max = 2048, message = "Image URL cannot exceed 2048 characters.")
    String imageUrl

) {}