package com.gamestore.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record DashboardResponse(
    BigDecimal revenueThisMonth,
    double revenueMonthChangePercent,
    long ordersThisMonth,
    double ordersMonthChangePercent,
    long activeProductsCount,
    long totalProductsCount,
    long totalCategoriesCount,
    BigDecimal periodRevenue,
    long periodOrders,
    double periodChangePercent,
    List<DailySalesPoint> performanceSeries,
    List<CategorySalesPoint> categoryBreakdown
) {
    public record DailySalesPoint(
        String dateLabel,
        BigDecimal revenue,
        long orders
    ) {}

    public record CategorySalesPoint(
        UUID categoryId,
        String categoryName,
        BigDecimal revenue,
        long unitsSold,
        double percentage
    ) {}
}
