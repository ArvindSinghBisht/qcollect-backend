package com.example.qcollect.dashboard.service;

import com.example.qcollect.common.enums.RoleType;
import com.example.qcollect.common.exception.ResourceNotFoundException;
import com.example.qcollect.dashboard.dto.*;
import com.example.qcollect.dashboard.repository.DashboardRepository;
import com.example.qcollect.project.enums.ProjectRole;
import com.example.qcollect.project.repository.ProjectMembershipProjection;
import com.example.qcollect.project.repository.ProjectUserRepository;
import com.example.qcollect.project.service.ProjectAuthorizationService;
import com.example.qcollect.submission.enums.SubmissionStatus;
import com.example.qcollect.user.entity.User;
import com.example.qcollect.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final DashboardRepository dashboardRepository;

    private final ProjectAuthorizationService authorizationService;

    private final ProjectUserRepository projectUserRepository;

    private final UserRepository userRepository;

    @Override
    public ProjectDashboardResponse getProjectDashboard(
            UUID projectId,
            UUID loggedInUserId) {

        authorizationService.requireProjectAdmin(
                projectId,
                loggedInUserId);

        Long forms =
                dashboardRepository.countForms(projectId);

        Long accessors =
                dashboardRepository.countMembersByRole(
                        projectId,
                        ProjectRole.ACCESSOR.name());

        Long qualityCheckers =
                dashboardRepository.countMembersByRole(
                        projectId,
                        ProjectRole.QUALITY_CHECKER.name());

        Long draft =
                dashboardRepository.countByStatus(
                        projectId,
                        SubmissionStatus.DRAFT);

        Long submitted =
                dashboardRepository.countByStatus(
                        projectId,
                        SubmissionStatus.SUBMITTED);

        Long approved =
                dashboardRepository.countByStatus(
                        projectId,
                        SubmissionStatus.APPROVED);

        Long rejected =
                dashboardRepository.countByStatus(
                        projectId,
                        SubmissionStatus.REJECTED);

        return ProjectDashboardResponse.builder()
                .forms(forms == null ? 0L : forms)
                .accessors(accessors == null ? 0L : accessors)
                .qualityCheckers(
                        qualityCheckers == null ? 0L : qualityCheckers)
                .draftSubmissions(draft == null ? 0L : draft)
                .submitted(submitted == null ? 0L : submitted)
                .approved(approved == null ? 0L : approved)
                .rejected(rejected == null ? 0L : rejected)
                .build();
    }

    @Override
    public AccessorDashboardResponse getAccessorDashboard(
            UUID accessorId) {

        Long total =
                dashboardRepository.countAccessorSubmissions(accessorId);

        Long draft =
                dashboardRepository.countAccessorByStatus(
                        accessorId,
                        SubmissionStatus.DRAFT);

        Long submitted =
                dashboardRepository.countAccessorByStatus(
                        accessorId,
                        SubmissionStatus.SUBMITTED);

        Long approved =
                dashboardRepository.countAccessorByStatus(
                        accessorId,
                        SubmissionStatus.APPROVED);

        Long rejected =
                dashboardRepository.countAccessorByStatus(
                        accessorId,
                        SubmissionStatus.REJECTED);

        return AccessorDashboardResponse.builder()
                .totalSubmissions(total == null ? 0L : total)
                .draft(draft == null ? 0L : draft)
                .submitted(submitted == null ? 0L : submitted)
                .approved(approved == null ? 0L : approved)
                .rejected(rejected == null ? 0L : rejected)
                .build();
    }

    @Override
    public QualityCheckerDashboardResponse getQualityCheckerDashboard(
            UUID qualityCheckerId) {

        Long reviewed =
                dashboardRepository.countQcReviewed(
                        qualityCheckerId);

        Long pending =
                dashboardRepository.pendingReviewsForQc(qualityCheckerId);

        Long approved =
                dashboardRepository.countQcByStatus(
                        qualityCheckerId,
                        SubmissionStatus.APPROVED);

        Long rejected =
                dashboardRepository.countQcByStatus(
                        qualityCheckerId,
                        SubmissionStatus.REJECTED);

        return QualityCheckerDashboardResponse.builder()
                .reviewed(reviewed == null ? 0L : reviewed)
                .pendingReviews(pending == null ? 0L : pending)
                .approved(approved == null ? 0L : approved)
                .rejected(rejected == null ? 0L : rejected)
                .build();
    }

    @Override
    public ProjectAdminDashboardResponse getProjectAdminDashboard(
            UUID loggedInUserId) {

        List<UUID> projectIds = projectUserRepository
                .findActiveMembershipsByUserId(loggedInUserId)
                .stream()
                .filter(membership ->
                        ProjectRole.PROJECT_ADMIN.name()
                                .equals(membership.getRoleName()))
                .map(ProjectMembershipProjection::getProjectId)
                .distinct()
                .toList();

        if (projectIds.isEmpty()) {
            return ProjectAdminDashboardResponse.builder()
                    .projects(0L)
                    .forms(0L)
                    .accessors(0L)
                    .qualityCheckers(0L)
                    .draftSubmissions(0L)
                    .submitted(0L)
                    .approved(0L)
                    .rejected(0L)
                    .build();
        }

        long forms = 0L;
        long accessors = 0L;
        long qualityCheckers = 0L;
        long draft = 0L;
        long submitted = 0L;
        long approved = 0L;
        long rejected = 0L;

        for (UUID projectId : projectIds) {
            forms += nz(dashboardRepository.countForms(projectId));
            accessors += nz(dashboardRepository.countMembersByRole(
                    projectId, ProjectRole.ACCESSOR.name()));
            qualityCheckers += nz(dashboardRepository.countMembersByRole(
                    projectId, ProjectRole.QUALITY_CHECKER.name()));
            draft += nz(dashboardRepository.countByStatus(
                    projectId, SubmissionStatus.DRAFT));
            submitted += nz(dashboardRepository.countByStatus(
                    projectId, SubmissionStatus.SUBMITTED));
            approved += nz(dashboardRepository.countByStatus(
                    projectId, SubmissionStatus.APPROVED));
            rejected += nz(dashboardRepository.countByStatus(
                    projectId, SubmissionStatus.REJECTED));
        }

        return ProjectAdminDashboardResponse.builder()
                .projects((long) projectIds.size())
                .forms(forms)
                .accessors(accessors)
                .qualityCheckers(qualityCheckers)
                .draftSubmissions(draft)
                .submitted(submitted)
                .approved(approved)
                .rejected(rejected)
                .build();
    }

    @Override
    public DashboardCountsResponse getDashboardCounts(
            UUID loggedInUserId,
            String systemRole) {

        if (RoleType.SUPER_ADMIN.name().equals(systemRole)) {
            return DashboardCountsResponse.builder()
                    .projects(nz(dashboardRepository.totalProjects()))
                    .forms(nz(dashboardRepository.totalForms()))
                    .users(nz(dashboardRepository.totalUsers()))
                    .submissions(nz(dashboardRepository.totalSubmissions()))
                    .pending(nz(dashboardRepository.countAllByStatus(
                            SubmissionStatus.SUBMITTED)))
                    .approved(nz(dashboardRepository.countAllByStatus(
                            SubmissionStatus.APPROVED)))
                    .rejected(nz(dashboardRepository.countAllByStatus(
                            SubmissionStatus.REJECTED)))
                    .build();
        }

        if (RoleType.TENANT_ADMIN.name().equals(systemRole)) {
            UUID tenantId = requireUser(loggedInUserId).getTenantId();
            return DashboardCountsResponse.builder()
                    .projects(nz(dashboardRepository.countProjectsByTenant(tenantId)))
                    .forms(nz(dashboardRepository.countFormsByTenant(tenantId)))
                    .users(nz(dashboardRepository.countUsersByTenant(tenantId)))
                    .submissions(nz(dashboardRepository.countSubmissionsByTenant(tenantId)))
                    .pending(nz(dashboardRepository.countByTenantAndStatus(
                            tenantId, SubmissionStatus.SUBMITTED)))
                    .approved(nz(dashboardRepository.countByTenantAndStatus(
                            tenantId, SubmissionStatus.APPROVED)))
                    .rejected(nz(dashboardRepository.countByTenantAndStatus(
                            tenantId, SubmissionStatus.REJECTED)))
                    .build();
        }

        List<UUID> projectIds = membershipProjectIds(loggedInUserId);
        if (projectIds.isEmpty()) {
            return DashboardCountsResponse.builder()
                    .projects(0L)
                    .forms(0L)
                    .users(0L)
                    .submissions(0L)
                    .pending(0L)
                    .approved(0L)
                    .rejected(0L)
                    .build();
        }

        return DashboardCountsResponse.builder()
                .projects(nz(dashboardRepository.countProjectsByIds(projectIds)))
                .forms(nz(dashboardRepository.countFormsByProjectIds(projectIds)))
                .users(nz(dashboardRepository.countMembersByProjectIds(projectIds)))
                .submissions(nz(dashboardRepository.countSubmissionsByProjectIds(projectIds)))
                .pending(nz(dashboardRepository.countByProjectIdsAndStatus(
                        projectIds, SubmissionStatus.SUBMITTED)))
                .approved(nz(dashboardRepository.countByProjectIdsAndStatus(
                        projectIds, SubmissionStatus.APPROVED)))
                .rejected(nz(dashboardRepository.countByProjectIdsAndStatus(
                        projectIds, SubmissionStatus.REJECTED)))
                .build();
    }

    @Override
    public ProgressResponse getProjectProgress(
            UUID projectId,
            UUID loggedInUserId) {

        authorizationService.requireProjectAdmin(
                projectId,
                loggedInUserId);

        Long approved =
                dashboardRepository.countByStatus(
                        projectId,
                        SubmissionStatus.APPROVED);

        Long total =
                dashboardRepository.countSubmissions(projectId);

        approved = approved == null ? 0L : approved;
        total = total == null ? 0L : total;

        Long remaining = Math.max(0L, total - approved);

        return ProgressResponse.builder()
                .completed(approved)
                .remaining(remaining)
                .build();
    }

    @Override
    public List<ActivityResponse> getRecentActivities(
            UUID loggedInUserId,
            String systemRole) {

        List<com.example.qcollect.submission.entity.Submission> submissions;

        if (RoleType.SUPER_ADMIN.name().equals(systemRole)) {
            submissions = dashboardRepository.recentActivities();
        } else if (RoleType.TENANT_ADMIN.name().equals(systemRole)) {
            UUID tenantId = requireUser(loggedInUserId).getTenantId();
            submissions = dashboardRepository.recentActivitiesByTenant(tenantId);
        } else {
            List<UUID> projectIds = membershipProjectIds(loggedInUserId);
            if (projectIds.isEmpty()) {
                return List.of();
            }
            submissions = dashboardRepository.recentActivitiesByProjectIds(projectIds);
        }

        return submissions
                .stream()
                .limit(20)
                .map(submission -> ActivityResponse.builder()
                        .type("Submission")
                        .userName(
                                submission.getAccessor().getFirstName()
                                        + " "
                                        + submission.getAccessor().getLastName())
                        .description(
                                "Submitted form : "
                                        + submission.getForm().getName())
                        .createdAt(submission.getCreatedAt())
                        .build())
                .toList();
    }

    @Override
    public List<TrendResponse> getSubmissionTrend(
            int lastDays,
            UUID loggedInUserId,
            String systemRole) {

        LocalDateTime start =
                LocalDateTime.now().minusDays(lastDays);

        List<com.example.qcollect.submission.entity.Submission> submissions;

        if (RoleType.SUPER_ADMIN.name().equals(systemRole)) {
            submissions = dashboardRepository.submissionTrend(start);
        } else if (RoleType.TENANT_ADMIN.name().equals(systemRole)) {
            UUID tenantId = requireUser(loggedInUserId).getTenantId();
            submissions = dashboardRepository.submissionTrendByTenant(start, tenantId);
        } else {
            List<UUID> projectIds = membershipProjectIds(loggedInUserId);
            if (projectIds.isEmpty()) {
                return List.of();
            }
            submissions = dashboardRepository.submissionTrendByProjectIds(start, projectIds);
        }

        Map<LocalDate, Long> grouped =
                submissions
                        .stream()
                        .collect(Collectors.groupingBy(
                                s -> s.getCreatedAt().toLocalDate(),
                                Collectors.counting()));

        return grouped.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry ->
                        TrendResponse.builder()
                                .date(entry.getKey())
                                .total(entry.getValue())
                                .build())
                .toList();
    }

    @Override
    public List<MonthlyDashboardResponse> getMonthlyDashboard(
            UUID projectId,
            UUID loggedInUserId) {

        authorizationService.requireProjectAdmin(
                projectId,
                loggedInUserId);

        Map<Month, Long> submitted =
                dashboardRepository
                        .findByForm_Project_IdAndStatus(
                                projectId,
                                SubmissionStatus.SUBMITTED)
                        .stream()
                        .collect(Collectors.groupingBy(
                                s -> s.getCreatedAt().getMonth(),
                                Collectors.counting()));

        Map<Month, Long> approved =
                dashboardRepository
                        .findByForm_Project_IdAndStatus(
                                projectId,
                                SubmissionStatus.APPROVED)
                        .stream()
                        .collect(Collectors.groupingBy(
                                s -> s.getCreatedAt().getMonth(),
                                Collectors.counting()));

        List<MonthlyDashboardResponse> result =
                new ArrayList<>();

        for (Month month : Month.values()) {

            result.add(
                    MonthlyDashboardResponse.builder()
                            .month(month.name())
                            .submitted(
                                    submitted.getOrDefault(month, 0L))
                            .approved(
                                    approved.getOrDefault(month, 0L))
                            .build());
        }

        return result;
    }

    @Override
    public void refreshDashboardCache() {

        // Future implementation:
        // - Reload dashboard counts
        // - Warm up cache
        // - Refresh statistics
    }

    private User requireUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private List<UUID> membershipProjectIds(UUID userId) {
        return projectUserRepository
                .findActiveMembershipsByUserId(userId)
                .stream()
                .map(ProjectMembershipProjection::getProjectId)
                .distinct()
                .toList();
    }

    private static long nz(Long value) {
        return value == null ? 0L : value;
    }
}
