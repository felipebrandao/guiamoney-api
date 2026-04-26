package com.guiamoney.api.dashboard.controller;

import jakarta.validation.constraints.Pattern;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.guiamoney.api.dashboard.dto.DashboardSummaryResponse;
import com.guiamoney.api.dashboard.service.DashboardService;

@Validated
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public DashboardSummaryResponse getSummary(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false)
            @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "month must follow pattern yyyy-MM") String month
    ) {
        return dashboardService.getSummary(jwt, month);
    }
}
