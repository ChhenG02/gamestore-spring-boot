package com.gamestore.sales.service;

import com.gamestore.common.exception.ResourceNotFoundException;
import com.gamestore.products.entity.Product;
import com.gamestore.products.entity.ProductStatus;
import com.gamestore.products.repository.ProductRepository;
import com.gamestore.sales.dto.CreateSaleRequest;
import com.gamestore.sales.dto.SaleItemRequest;
import com.gamestore.sales.dto.SaleItemResponse;
import com.gamestore.sales.dto.SaleResponse;
import com.gamestore.sales.entity.Sale;
import com.gamestore.sales.entity.SaleItem;
import com.gamestore.sales.entity.SaleStatus;
import com.gamestore.sales.repository.SaleRepository;
import com.gamestore.users.entity.User;
import com.gamestore.users.entity.UserRole;
import com.gamestore.users.entity.UserStatus;
import com.gamestore.users.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SaleService {

    private static final DateTimeFormatter DATE_FORMATTER =
        DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a", Locale.US);

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public SaleService(
        SaleRepository saleRepository,
        ProductRepository productRepository,
        UserRepository userRepository
    ) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<SaleResponse> findSalesForUser(UUID userId) {
        User user = getActiveUser(userId);
        List<Sale> sales = user.getRole() == UserRole.ADMIN
            ? saleRepository.findAllByOrderByCreatedAtDesc()
            : saleRepository.findAllByCashierIdOrderByCreatedAtDesc(user.getId());

        return sales.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SaleResponse findBySaleNumber(String saleNumber, UUID userId) {
        User user = getActiveUser(userId);
        Sale sale = saleRepository.findBySaleNumber(saleNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Sale not found: " + saleNumber));

        if (user.getRole() != UserRole.ADMIN && !sale.getCashier().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You do not have permission to view this sale."
            );
        }

        return toResponse(sale);
    }

    @Transactional
    public SaleResponse createSale(UUID userId, CreateSaleRequest request) {
        User cashier = getActiveUser(userId);

        Map<UUID, Integer> mergedQuantities = new LinkedHashMap<>();
        for (SaleItemRequest itemReq : request.items()) {
            mergedQuantities.merge(itemReq.productId(), itemReq.quantity(), Integer::sum);
        }

        Map<UUID, Product> productsById = productRepository.findAllById(mergedQuantities.keySet())
            .stream()
            .collect(Collectors.toMap(Product::getId, Function.identity()));

        if (productsById.size() != mergedQuantities.size()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "One or more selected products could not be found."
            );
        }

        Sale sale = new Sale();
        sale.setCashier(cashier);
        sale.setCashierName(cashier.getFullName());
        sale.setPaymentMethod(
            request.paymentMethod() != null && !request.paymentMethod().isBlank()
                ? request.paymentMethod().trim()
                : "Cash"
        );
        sale.setStatus(SaleStatus.Completed);

        BigDecimal subtotal = BigDecimal.ZERO;
        int totalItemCount = 0;

        for (Map.Entry<UUID, Integer> entry : mergedQuantities.entrySet()) {
            Product product = productsById.get(entry.getKey());
            if (product.getStatus() != ProductStatus.ACTIVE) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product \"" + product.getName() + "\" is inactive and cannot be sold."
                );
            }

            int quantity = entry.getValue();
            BigDecimal unitPrice = product.getSellingPrice().setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineSubtotal = unitPrice.multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);

            SaleItem saleItem = new SaleItem();
            saleItem.setProduct(product);
            saleItem.setProductName(product.getName());
            saleItem.setSku(product.getSku());
            saleItem.setUnitPrice(unitPrice);
            saleItem.setQuantity(quantity);
            saleItem.setSubtotal(lineSubtotal);

            sale.addItem(saleItem);
            subtotal = subtotal.add(lineSubtotal);
            totalItemCount += quantity;
        }

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal;
        BigDecimal amountReceived = request.amountReceived().setScale(2, RoundingMode.HALF_UP);

        if (amountReceived.compareTo(total) < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                String.format(
                    Locale.US,
                    "Amount received ($%.2f) is less than total due ($%.2f).",
                    amountReceived,
                    total
                )
            );
        }

        BigDecimal changeDue = amountReceived.subtract(total).setScale(2, RoundingMode.HALF_UP);

        Long seq = saleRepository.nextSaleSequence();
        String saleNumber = String.format("GS-%d-%d", Year.now().getValue(), seq);

        sale.setSaleNumber(saleNumber);
        sale.setItemCount(totalItemCount);
        sale.setSubtotal(subtotal);
        sale.setTotal(total);
        sale.setAmountReceived(amountReceived);
        sale.setChangeDue(changeDue);

        Sale saved = saleRepository.save(sale);
        return toResponse(saved);
    }

    private User getActiveUser(UUID userId) {
        return userRepository.findById(userId)
            .filter(u -> u.getStatus() == UserStatus.ACTIVE)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "User not found or inactive."
            ));
    }

    private SaleResponse toResponse(Sale sale) {
        List<SaleItemResponse> itemResponses = sale.getItems().stream()
            .map(item -> new SaleItemResponse(
                item.getProduct().getId(),
                item.getProductName(),
                item.getSku(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getSubtotal()
            ))
            .toList();

        return new SaleResponse(
            sale.getSaleNumber(),
            sale.getCreatedAt().format(DATE_FORMATTER),
            sale.getCashierName(),
            itemResponses,
            sale.getItemCount(),
            sale.getSubtotal(),
            sale.getTotal(),
            sale.getPaymentMethod(),
            sale.getAmountReceived(),
            sale.getChangeDue(),
            sale.getStatus().name()
        );
    }
}
