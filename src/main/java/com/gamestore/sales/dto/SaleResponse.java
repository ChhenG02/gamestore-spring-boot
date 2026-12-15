package com.gamestore.sales.dto;

import java.math.BigDecimal;
import java.util.List;

public record SaleResponse(
    String id,
    String date,
    String cashier,
    List<SaleItemResponse> items,
    Integer itemCount,
    BigDecimal subtotal,
    BigDecimal total,
    String paymentMethod,
    BigDecimal amountReceived,
    BigDecimal change,
    String status
) {}
