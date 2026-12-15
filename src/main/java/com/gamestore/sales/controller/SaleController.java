package com.gamestore.sales.controller;

import com.gamestore.sales.dto.CreateSaleRequest;
import com.gamestore.sales.dto.SaleResponse;
import com.gamestore.sales.service.SaleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sales")
@PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @GetMapping
    public ResponseEntity<List<SaleResponse>> getSales(
        @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(saleService.findSalesForUser(userId));
    }

    @GetMapping("/{saleNumber}")
    public ResponseEntity<SaleResponse> getSale(
        @PathVariable String saleNumber,
        @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(saleService.findBySaleNumber(saleNumber, userId));
    }

    @PostMapping
    public ResponseEntity<SaleResponse> createSale(
        @AuthenticationPrincipal Jwt jwt,
        @Valid @RequestBody CreateSaleRequest request
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        SaleResponse created = saleService.createSale(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
