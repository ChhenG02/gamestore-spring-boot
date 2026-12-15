package com.gamestore.dashboard.service;

import com.gamestore.categories.entity.Category;
import com.gamestore.categories.entity.CategoryStatus;
import com.gamestore.categories.repository.CategoryRepository;
import com.gamestore.dashboard.dto.DashboardResponse;
import com.gamestore.dashboard.dto.DashboardResponse.CategorySalesPoint;
import com.gamestore.dashboard.dto.DashboardResponse.DailySalesPoint;
import com.gamestore.products.entity.Product;
import com.gamestore.products.entity.ProductStatus;
import com.gamestore.products.repository.ProductRepository;
import com.gamestore.sales.entity.Sale;
import com.gamestore.sales.entity.SaleItem;
import com.gamestore.sales.entity.SaleStatus;
import com.gamestore.sales.repository.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class DashboardService {

    private static final DateTimeFormatter LABEL_FORMATTER =
        DateTimeFormatter.ofPattern("MMM dd", Locale.US);

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public DashboardService(
        SaleRepository saleRepository,
        ProductRepository productRepository,
        CategoryRepository categoryRepository
    ) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(String period, String timezone) {
        ZoneId targetZone = resolveZone(timezone);
        ZoneId systemZone = ZoneId.systemDefault();
        int periodDays = switch (period == null ? "7d" : period) {
            case "30d" -> 30;
            case "90d" -> 90;
            default -> 7;
        };

        List<Sale> completedSales = saleRepository.findAllByOrderByCreatedAtDesc()
            .stream()
            .filter(s -> s.getStatus() == SaleStatus.Completed)
            .toList();

        LocalDate today = LocalDate.now(targetZone);
        YearMonth currentMonth = YearMonth.from(today);
        YearMonth previousMonth = currentMonth.minusMonths(1);

        BigDecimal revenueThisMonth = BigDecimal.ZERO;
        BigDecimal revenuePrevMonth = BigDecimal.ZERO;
        long ordersThisMonth = 0;
        long ordersPrevMonth = 0;

        LocalDate periodStart = today.minusDays(periodDays - 1L);
        LocalDate prevPeriodStart = periodStart.minusDays(periodDays);
        LocalDate prevPeriodEnd = periodStart.minusDays(1);

        BigDecimal periodRevenue = BigDecimal.ZERO;
        BigDecimal prevPeriodRevenue = BigDecimal.ZERO;
        long periodOrders = 0;

        Map<LocalDate, BigDecimal> dailyRevenue = new LinkedHashMap<>();
        Map<LocalDate, Long> dailyOrders = new LinkedHashMap<>();
        for (int i = 0; i < periodDays; i++) {
            LocalDate d = periodStart.plusDays(i);
            dailyRevenue.put(d, BigDecimal.ZERO);
            dailyOrders.put(d, 0L);
        }

        Map<UUID, BigDecimal> categoryRevenue = new HashMap<>();
        Map<UUID, Long> categoryUnits = new HashMap<>();

        for (Sale sale : completedSales) {
            LocalDate saleDate = sale.getCreatedAt()
                .atZone(systemZone)
                .withZoneSameInstant(targetZone)
                .toLocalDate();

            YearMonth saleMonth = YearMonth.from(saleDate);
            if (saleMonth.equals(currentMonth)) {
                revenueThisMonth = revenueThisMonth.add(sale.getTotal());
                ordersThisMonth++;
            } else if (saleMonth.equals(previousMonth)) {
                revenuePrevMonth = revenuePrevMonth.add(sale.getTotal());
                ordersPrevMonth++;
            }

            if (!saleDate.isBefore(periodStart) && !saleDate.isAfter(today)) {
                periodRevenue = periodRevenue.add(sale.getTotal());
                periodOrders++;
                dailyRevenue.computeIfPresent(saleDate, (k, v) -> v.add(sale.getTotal()));
                dailyOrders.computeIfPresent(saleDate, (k, v) -> v + 1L);
            } else if (!saleDate.isBefore(prevPeriodStart) && !saleDate.isAfter(prevPeriodEnd)) {
                prevPeriodRevenue = prevPeriodRevenue.add(sale.getTotal());
            }

            for (SaleItem item : sale.getItems()) {
                UUID catId = item.getProduct().getCategory().getId();
                categoryRevenue.merge(catId, item.getSubtotal(), BigDecimal::add);
                categoryUnits.merge(catId, item.getQuantity().longValue(), Long::sum);
            }
        }

        List<DailySalesPoint> performanceSeries = dailyRevenue.entrySet().stream()
            .map(e -> new DailySalesPoint(
                e.getKey().format(LABEL_FORMATTER),
                e.getValue().setScale(2, RoundingMode.HALF_UP),
                dailyOrders.getOrDefault(e.getKey(), 0L)
            ))
            .toList();

        List<Product> allProducts = productRepository.findAll();
        long totalProductsCount = allProducts.size();
        long activeProductsCount = allProducts.stream()
            .filter(p -> p.getStatus() == ProductStatus.ACTIVE)
            .count();

        List<Category> activeCategories = categoryRepository.findAll().stream()
            .filter(c -> c.getStatus() == CategoryStatus.ACTIVE)
            .toList();

        BigDecimal totalCategoryRevenue = categoryRevenue.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<CategorySalesPoint> categoryBreakdown = activeCategories.stream()
            .map(cat -> {
                BigDecimal rev = categoryRevenue.getOrDefault(cat.getId(), BigDecimal.ZERO)
                    .setScale(2, RoundingMode.HALF_UP);
                long units = categoryUnits.getOrDefault(cat.getId(), 0L);
                double pct = totalCategoryRevenue.compareTo(BigDecimal.ZERO) > 0
                    ? rev.multiply(BigDecimal.valueOf(100))
                        .divide(totalCategoryRevenue, 1, RoundingMode.HALF_UP)
                        .doubleValue()
                    : 0.0;
                return new CategorySalesPoint(cat.getId(), cat.getName(), rev, units, pct);
            })
            .sorted((a, b) -> b.revenue().compareTo(a.revenue()))
            .toList();

        return new DashboardResponse(
            revenueThisMonth.setScale(2, RoundingMode.HALF_UP),
            calcChangePercent(revenueThisMonth, revenuePrevMonth),
            ordersThisMonth,
            calcChangePercent(BigDecimal.valueOf(ordersThisMonth), BigDecimal.valueOf(ordersPrevMonth)),
            activeProductsCount,
            totalProductsCount,
            activeCategories.size(),
            periodRevenue.setScale(2, RoundingMode.HALF_UP),
            periodOrders,
            calcChangePercent(periodRevenue, prevPeriodRevenue),
            performanceSeries,
            categoryBreakdown
        );
    }

    private ZoneId resolveZone(String timezone) {
        if (timezone == null || timezone.isBlank()) {
            return ZoneOffset.UTC;
        }
        try {
            return ZoneId.of(timezone.trim());
        } catch (Exception ignored) {
            return ZoneOffset.UTC;
        }
    }

    private double calcChangePercent(BigDecimal current, BigDecimal previous) {
        if (previous.compareTo(BigDecimal.ZERO) == 0) {
            return current.compareTo(BigDecimal.ZERO) > 0 ? 100.0 : 0.0;
        }
        return current.subtract(previous)
            .multiply(BigDecimal.valueOf(100))
            .divide(previous, 1, RoundingMode.HALF_UP)
            .doubleValue();
    }
}
