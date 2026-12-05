package com.example.qcollect.dashboard.controller;

import com.example.qcollect.auth.security.CustomUserDetails;
import com.example.qcollect.common.dto.ApiResponse;
import com.example.qcollect.dashboard.dto.*;
import com.example.qcollect.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Global / scoped Dashboard Counts
     */
    @GetMapping("/counts")
    public ApiResponse<DashboardCountsResponse> getCounts(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ApiResponse.<DashboardCountsResponse>builder()
                .success(true)
                .message("Dashboard counts fetched successfully")
                .data(dashboardService.getDashboardCounts(
                        userDetails.getUserId(),
                        userDetails.getUser().getSystemRole().getName()))
                .build();
    }

    /**
     * Project Dashboard
     */
    @GetMapping("/projects/{projectId}")
    public ApiResponse<ProjectDashboardResponse> getProjectDashboard(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ApiResponse.<ProjectDashboardResponse>builder()
                .success(true)
                .message("Project dashboard fetched successfully")
                .data(
                        dashboardService.getProjectDashboard(
                                projectId,
                                userDetails.getUserId()))
                .build();
    }

    /**
     * Project Progress
     */
    @GetMapping("/projects/{projectId}/progress")
    public ApiResponse<ProgressResponse> getProjectProgress(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ApiResponse.<ProgressResponse>builder()
                .success(true)
                .message("Project progress fetched successfully")
                .data(
                        dashboardService.getProjectProgress(
                                projectId,
                                userDetails.getUserId()))
                .build();
    }

    /**
     * Monthly Dashboard
     */
    @GetMapping("/projects/{projectId}/monthly")
    public ApiResponse<List<MonthlyDashboardResponse>> getMonthlyDashboard(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ApiResponse.<List<MonthlyDashboardResponse>>builder()
                .success(true)
                .message("Monthly dashboard fetched successfully")
                .data(
                        dashboardService.getMonthlyDashboard(
                                projectId,
                                userDetails.getUserId()))
                .build();
    }

    /**
     * Submission Trends
     */
    @GetMapping("/trends")
    public ApiResponse<List<TrendResponse>> getSubmissionTrend(
            @RequestParam(defaultValue = "30") int days,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ApiResponse.<List<TrendResponse>>builder()
                .success(true)
                .message("Submission trends fetched successfully")
                .data(dashboardService.getSubmissionTrend(
                        days,
                        userDetails.getUserId(),
                        userDetails.getUser().getSystemRole().getName()))
                .build();
    }

    /**
     * Recent Activities
     */
    @GetMapping("/activities")
    public ApiResponse<List<ActivityResponse>> getRecentActivities(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ApiResponse.<List<ActivityResponse>>builder()
                .success(true)
                .message("Recent activities fetched successfully")
                .data(dashboardService.getRecentActivities(
                        userDetails.getUserId(),
                        userDetails.getUser().getSystemRole().getName()))
                .build();
    }

    /**
     * Accessor Dashboard
     */
    @GetMapping("/accessor")
    public ApiResponse<AccessorDashboardResponse> getAccessorDashboard(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ApiResponse.<AccessorDashboardResponse>builder()
                .success(true)
                .message("Accessor dashboard fetched successfully")
                .data(
                        dashboardService.getAccessorDashboard(
                                userDetails.getUserId()))
                .build();
    }

    /**
     * Quality Checker Dashboard
     */
    @GetMapping("/quality-checker")
    public ApiResponse<QualityCheckerDashboardResponse> getQualityCheckerDashboard(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ApiResponse.<QualityCheckerDashboardResponse>builder()
                .success(true)
                .message("Quality Checker dashboard fetched successfully")
                .data(
                        dashboardService.getQualityCheckerDashboard(
                                userDetails.getUserId()))
                .build();
    }

    /**
     * Project Admin Dashboard (aggregated across PROJECT_ADMIN memberships)
     */
    @GetMapping("/project-admin")
    public ApiResponse<ProjectAdminDashboardResponse> getProjectAdminDashboard(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ApiResponse.<ProjectAdminDashboardResponse>builder()
                .success(true)
                .message("Project Admin dashboard fetched successfully")
                .data(
                        dashboardService.getProjectAdminDashboard(
                                userDetails.getUserId()))
                .build();
    }
}
