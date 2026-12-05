package com.example.qcollect.notification.controller;

import com.example.qcollect.auth.security.CustomUserDetails;
import com.example.qcollect.common.dto.ApiResponse;
import com.example.qcollect.notification.dto.NotificationResponse;
import com.example.qcollect.notification.dto.UnreadCountResponse;
import com.example.qcollect.notification.service.NotificationService;
import com.example.qcollect.role.entity.Role;
import com.example.qcollect.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationControllerAuthTest {

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private NotificationController notificationController;

    @Test
    void getMyNotificationsUsesUserIdNotEmailSubject() {
        UUID userId = UUID.fromString("3cbc615d-8536-4b32-ad45-1aeee27db53d");
        CustomUserDetails principal = principal(userId, "projectadmin@gmail.com");

        when(notificationService.getMyNotifications(userId)).thenReturn(List.of());

        ApiResponse<List<NotificationResponse>> response =
                notificationController.getMyNotifications(principal);

        assertTrue(response.isSuccess());
        assertEquals(0, response.getData().size());
        verify(notificationService).getMyNotifications(userId);
    }

    @Test
    void unreadCountUsesUserIdNotEmailSubject() {
        UUID userId = UUID.fromString("545f079b-bdad-4dcf-afe0-3bdd3fcb6d52");
        CustomUserDetails principal = principal(userId, "assessor@example.com");

        when(notificationService.getUnreadCount(userId))
                .thenReturn(UnreadCountResponse.builder().count(0L).build());

        ApiResponse<UnreadCountResponse> response =
                notificationController.getUnreadCount(principal);

        assertTrue(response.isSuccess());
        assertEquals(0L, response.getData().getCount());
        verify(notificationService).getUnreadCount(userId);
    }

    private static CustomUserDetails principal(UUID userId, String email) {
        Role role = new Role();
        role.setName("USER");

        User user = new User();
        user.setId(userId);
        user.setEmail(email);
        user.setPassword("x");
        user.setFirstName("Test");
        user.setActive(true);
        user.setSystemRole(role);

        return new CustomUserDetails(user);
    }
}
