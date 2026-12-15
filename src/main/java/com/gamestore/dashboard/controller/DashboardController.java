package com.gamestore.dashboard.controller;

import com.gamestore.dashboard.dto.DashboardResponse;
import com.gamestore.dashboard.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(
        @RequestParam(defaultValue = "7d") String period,
        @RequestParam(defaultValue = "UTC") String timezone
    ) {
        return ResponseEntity.ok(dashboardService.getDashboard(period, timezone));
    }
}
