package com.example.qcollect.dashboard.service;

import com.example.qcollect.dashboard.dto.*;

import java.util.List;
import java.util.UUID;

public interface DashboardService {

    ProjectDashboardResponse getProjectDashboard(
            UUID projectId,
            UUID loggedInUserId);

    AccessorDashboardResponse getAccessorDashboard(
            UUID accessorId);

    QualityCheckerDashboardResponse getQualityCheckerDashboard(
            UUID qualityCheckerId);

    ProjectAdminDashboardResponse getProjectAdminDashboard(
            UUID loggedInUserId);

    DashboardCountsResponse getDashboardCounts(
            UUID loggedInUserId,
            String systemRole);

    ProgressResponse getProjectProgress(
            UUID projectId,
            UUID loggedInUserId);

    List<ActivityResponse> getRecentActivities(
            UUID loggedInUserId,
            String systemRole);

    List<TrendResponse> getSubmissionTrend(
            int lastDays,
            UUID loggedInUserId,
            String systemRole);

    List<MonthlyDashboardResponse> getMonthlyDashboard(
            UUID projectId,
            UUID loggedInUserId);

    void refreshDashboardCache();
}
