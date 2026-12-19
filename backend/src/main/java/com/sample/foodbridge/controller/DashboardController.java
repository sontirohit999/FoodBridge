
package com.sample.foodbridge.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sample.foodbridge.dto.DashboardResponse;
import com.sample.foodbridge.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/donor")
    public DashboardResponse getDonorDashboard() {
        return dashboardService.getDonorDashboard();
    }

    @GetMapping("/recipient")
    public DashboardResponse getRecipientDashboard() {
        return dashboardService.getRecipientDashboard();
    }

    @GetMapping("/volunteer")
    public DashboardResponse getVolunteerDashboard() {
        return dashboardService.getVolunteerDashboard();
    }

    @GetMapping("/admin")
    public DashboardResponse getAdminDashboard() {
        return dashboardService.getAdminDashboard();
    }
}
