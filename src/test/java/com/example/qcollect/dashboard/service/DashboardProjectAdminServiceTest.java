package com.example.qcollect.dashboard.service;

import com.example.qcollect.dashboard.dto.ProjectAdminDashboardResponse;
import com.example.qcollect.dashboard.repository.DashboardRepository;
import com.example.qcollect.project.enums.ProjectRole;
import com.example.qcollect.project.repository.ProjectMembershipProjection;
import com.example.qcollect.project.repository.ProjectUserRepository;
import com.example.qcollect.project.service.ProjectAuthorizationService;
import com.example.qcollect.submission.enums.SubmissionStatus;
import com.example.qcollect.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardProjectAdminServiceTest {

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
    void aggregatesOnlyProjectAdminMemberships() {
        UUID userId = UUID.fromString("3cbc615d-8536-4b32-ad45-1aeee27db53d");
        UUID adminProject = UUID.fromString("e4a3f469-0535-4d60-93d0-2ef0c2dd6dfc");
        UUID accessorProject = UUID.fromString("7ef0c189-a156-4ec8-ab04-73627d5849e8");

        when(projectUserRepository.findActiveMembershipsByUserId(userId)).thenReturn(List.of(
                membership(adminProject, ProjectRole.PROJECT_ADMIN.name()),
                membership(accessorProject, ProjectRole.ACCESSOR.name())
        ));

        when(dashboardRepository.countForms(adminProject)).thenReturn(3L);
        when(dashboardRepository.countMembersByRole(adminProject, ProjectRole.ACCESSOR.name()))
                .thenReturn(1L);
        when(dashboardRepository.countMembersByRole(adminProject, ProjectRole.QUALITY_CHECKER.name()))
                .thenReturn(1L);
        when(dashboardRepository.countByStatus(adminProject, SubmissionStatus.DRAFT)).thenReturn(6L);
        when(dashboardRepository.countByStatus(adminProject, SubmissionStatus.SUBMITTED)).thenReturn(5L);
        when(dashboardRepository.countByStatus(adminProject, SubmissionStatus.APPROVED)).thenReturn(8L);
        when(dashboardRepository.countByStatus(adminProject, SubmissionStatus.REJECTED)).thenReturn(2L);

        ProjectAdminDashboardResponse response =
                dashboardService.getProjectAdminDashboard(userId);

        assertEquals(1L, response.getProjects());
        assertEquals(3L, response.getForms());
        assertEquals(5L, response.getSubmitted());
        assertEquals(8L, response.getApproved());
        assertEquals(2L, response.getRejected());
    }

    @Test
    void emptyWhenNoProjectAdminMembership() {
        UUID userId = UUID.randomUUID();
        when(projectUserRepository.findActiveMembershipsByUserId(userId)).thenReturn(List.of());

        ProjectAdminDashboardResponse response =
                dashboardService.getProjectAdminDashboard(userId);

        assertEquals(0L, response.getProjects());
        assertEquals(0L, response.getApproved());
        assertEquals(0L, response.getRejected());
    }

    private static ProjectMembershipProjection membership(UUID projectId, String roleName) {
        return new ProjectMembershipProjection() {
            @Override
            public UUID getProjectId() {
                return projectId;
            }

            @Override
            public String getProjectName() {
                return "Project";
            }

            @Override
            public UUID getRoleId() {
                return UUID.randomUUID();
            }

            @Override
            public String getRoleName() {
                return roleName;
            }
        };
    }
}
