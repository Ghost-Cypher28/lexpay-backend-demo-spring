package com.lexpay.api.controller;

import com.lexpay.api.dto.DashboardDtos.ChartResponse;
import com.lexpay.api.dto.DashboardDtos.DashboardResponse;
import com.lexpay.api.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardResponse dashboard() {
        return dashboardService.dashboard();
    }

    @GetMapping("/chart")
    public ChartResponse chart() {
        return dashboardService.chart();
    }
}
