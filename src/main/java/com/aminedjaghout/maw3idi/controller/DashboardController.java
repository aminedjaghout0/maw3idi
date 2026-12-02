package com.aminedjaghout.maw3idi.controller;

import com.aminedjaghout.maw3idi.dto.OwnerDtos.DashboardSummary;
import com.aminedjaghout.maw3idi.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Owner: dashboard numbers for the home screen. */
@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Owner — dashboard")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Operation(summary = "Summary numbers (today, pending, next 7 days, services)")
    @GetMapping("/summary")
    public DashboardSummary summary() {
        return dashboardService.summary();
    }
}
