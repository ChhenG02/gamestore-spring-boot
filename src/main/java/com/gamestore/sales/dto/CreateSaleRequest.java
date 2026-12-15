package com.gamestore.sales.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record CreateSaleRequest(
    @NotEmpty(message = "Cart items cannot be empty")
    List<@Valid SaleItemRequest> items,

    @NotNull(message = "Amount received is required")
    @DecimalMin(value = "0.00", message = "Amount received cannot be negative")
    BigDecimal amountReceived,

    String paymentMethod
) {}
