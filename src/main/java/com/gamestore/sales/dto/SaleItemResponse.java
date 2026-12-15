package com.gamestore.sales.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record SaleItemResponse(
    UUID productId,
    String productName,
    String sku,
    BigDecimal unitPrice,
    Integer quantity,
    BigDecimal subtotal
) {}
