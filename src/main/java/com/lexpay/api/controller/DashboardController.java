package com.lexpay.api.controller;

import com.lexpay.api.dto.DashboardDtos.ChartResponse;
import com.lexpay.api.dto.DashboardDtos.DashboardResponse;
import com.lexpay.api.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Dashboard", description = "Summary metrics and charts, scoped to the caller's law firm")
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Operation(summary = "Dashboard summary",
            description = "Totals, six-month bill trend, bills by status, recent bills and top clients.")
    @GetMapping
    public DashboardResponse dashboard() {
        return dashboardService.dashboard();
    }

    @Operation(summary = "Monthly bill chart data", description = "Labels and counts for the last six months.")
    @GetMapping("/chart")
    public ChartResponse chart() {
        return dashboardService.chart();
    }
}
