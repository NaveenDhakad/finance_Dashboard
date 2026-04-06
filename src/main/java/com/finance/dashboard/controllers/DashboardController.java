package com.finance.dashboard.controllers;

import com.finance.dashboard.dtos.response.ApiResponse;
import com.finance.dashboard.dtos.response.DashboardSummaryResponse;
import com.finance.dashboard.services.DashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary(
            @RequestParam(defaultValue = "10") int recentLimit,
            @RequestParam(defaultValue = "6") int trendMonths) {
        DashboardSummaryResponse summary = dashboardService.getSummary(recentLimit, trendMonths);
        ApiResponse<DashboardSummaryResponse> res = ApiResponse.success("Dashboard summary fetched", summary, HttpStatus.OK.value());
        return ResponseEntity.ok(res);
    }
}
