package com.example.qcollect.dashboard.service;

import com.example.qcollect.common.enums.RoleType;
import com.example.qcollect.dashboard.dto.DashboardCountsResponse;
import com.example.qcollect.dashboard.repository.DashboardRepository;
import com.example.qcollect.project.repository.ProjectUserRepository;
import com.example.qcollect.project.service.ProjectAuthorizationService;
import com.example.qcollect.role.entity.Role;
import com.example.qcollect.submission.enums.SubmissionStatus;
import com.example.qcollect.user.entity.User;
import com.example.qcollect.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardCountsServiceTest {

    @Mock
    private DashboardRepository dashboardRepository;

    @Mock
    private ProjectAuthorizationService authorizationService;

    @Mock
    private ProjectUserRepository projectUserRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    @Test
    void superAdminCountsIncludeStatusBreakdown() {
        UUID userId = UUID.randomUUID();

        when(dashboardRepository.totalProjects()).thenReturn(24L);
        when(dashboardRepository.totalForms()).thenReturn(10L);
        when(dashboardRepository.totalUsers()).thenReturn(40L);
        when(dashboardRepository.totalSubmissions()).thenReturn(36L);
        when(dashboardRepository.countAllByStatus(SubmissionStatus.SUBMITTED)).thenReturn(9L);
        when(dashboardRepository.countAllByStatus(SubmissionStatus.APPROVED)).thenReturn(12L);
        when(dashboardRepository.countAllByStatus(SubmissionStatus.REJECTED)).thenReturn(5L);

        DashboardCountsResponse response = dashboardService.getDashboardCounts(
                userId,
                RoleType.SUPER_ADMIN.name()
        );

        assertEquals(24L, response.getProjects());
        assertEquals(10L, response.getForms());
        assertEquals(36L, response.getSubmissions());
        assertEquals(9L, response.getPending());
        assertEquals(12L, response.getApproved());
        assertEquals(5L, response.getRejected());
    }

    @Test
    void tenantAdminCountsAreTenantScopedWithStatus() {
        UUID userId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        User tenantAdmin = new User();
        tenantAdmin.setId(userId);
        tenantAdmin.setTenantId(tenantId);
        Role role = new Role();
        role.setName(RoleType.TENANT_ADMIN.name());
        tenantAdmin.setSystemRole(role);

        when(userRepository.findById(userId)).thenReturn(Optional.of(tenantAdmin));
        when(dashboardRepository.countProjectsByTenant(tenantId)).thenReturn(3L);
        when(dashboardRepository.countFormsByTenant(tenantId)).thenReturn(4L);
        when(dashboardRepository.countUsersByTenant(tenantId)).thenReturn(8L);
        when(dashboardRepository.countSubmissionsByTenant(tenantId)).thenReturn(20L);
        when(dashboardRepository.countByTenantAndStatus(tenantId, SubmissionStatus.SUBMITTED))
                .thenReturn(7L);
        when(dashboardRepository.countByTenantAndStatus(tenantId, SubmissionStatus.APPROVED))
                .thenReturn(10L);
        when(dashboardRepository.countByTenantAndStatus(tenantId, SubmissionStatus.REJECTED))
                .thenReturn(3L);

        DashboardCountsResponse response = dashboardService.getDashboardCounts(
                userId,
                RoleType.TENANT_ADMIN.name()
        );

        assertEquals(3L, response.getProjects());
        assertEquals(7L, response.getPending());
        assertEquals(10L, response.getApproved());
        assertEquals(3L, response.getRejected());
    }
}
