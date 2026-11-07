package com.gamestore.products.dto;

import com.gamestore.products.entity.ProductStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateProductStatusRequest(

    @NotNull(message = "Product status is required.")
    ProductStatus status

) {}