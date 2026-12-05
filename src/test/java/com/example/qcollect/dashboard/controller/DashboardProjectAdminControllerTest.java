package com.example.qcollect.dashboard.controller;

import com.example.qcollect.auth.security.CustomUserDetails;
import com.example.qcollect.common.dto.ApiResponse;
import com.example.qcollect.dashboard.dto.ProjectAdminDashboardResponse;
import com.example.qcollect.dashboard.service.DashboardService;
import com.example.qcollect.role.entity.Role;
import com.example.qcollect.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardProjectAdminControllerTest {

    @Mock
    private DashboardService dashboardService;

    @InjectMocks
    private DashboardController dashboardController;

    @Test
    void projectAdminUsesUserIdNotEmailSubject() {
        UUID userId = UUID.fromString("3cbc615d-8536-4b32-ad45-1aeee27db53d");
        CustomUserDetails principal = principal(userId, "projectadmin@gmail.com");

        ProjectAdminDashboardResponse payload = ProjectAdminDashboardResponse.builder()
                .projects(1L)
                .forms(3L)
                .accessors(1L)
                .qualityCheckers(1L)
                .draftSubmissions(6L)
                .submitted(5L)
                .approved(8L)
                .rejected(2L)
                .build();
        when(dashboardService.getProjectAdminDashboard(userId)).thenReturn(payload);

        ApiResponse<ProjectAdminDashboardResponse> response =
                dashboardController.getProjectAdminDashboard(principal);

        assertTrue(response.isSuccess());
        assertEquals(8L, response.getData().getApproved());
        assertEquals(2L, response.getData().getRejected());
        assertEquals(5L, response.getData().getSubmitted());
        verify(dashboardService).getProjectAdminDashboard(userId);
    }

    private static CustomUserDetails principal(UUID userId, String email) {
        Role role = new Role();
        role.setName("USER");

        User user = new User();
        user.setId(userId);
        user.setEmail(email);
        user.setPassword("x");
        user.setFirstName("Road");
        user.setActive(true);
        user.setSystemRole(role);

        return new CustomUserDetails(user);
    }
}
