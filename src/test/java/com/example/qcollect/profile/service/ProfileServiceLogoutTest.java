package com.example.qcollect.profile.service;

import com.example.qcollect.profile.entity.LoginActivity;
import com.example.qcollect.profile.repository.LoginActivityRepository;
import com.example.qcollect.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfileServiceLogoutTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private LoginActivityRepository loginActivityRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ProfileServiceImpl profileService;

    @Test
    void logoutClosesAllActiveSessionsWithoutThrowing() {
        UUID userId = UUID.randomUUID();
        LoginActivity first = LoginActivity.builder()
                .userId(userId)
                .loginTime(LocalDateTime.now().minusHours(2))
                .activeSession(true)
                .build();
        LoginActivity second = LoginActivity.builder()
                .userId(userId)
                .loginTime(LocalDateTime.now().minusMinutes(5))
                .activeSession(true)
                .build();

        when(loginActivityRepository.findByUserIdAndActiveSessionTrue(userId))
                .thenReturn(List.of(first, second));

        profileService.logout(userId);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<LoginActivity>> captor =
                ArgumentCaptor.forClass(List.class);
        verify(loginActivityRepository).saveAll(captor.capture());

        List<LoginActivity> saved = captor.getValue();
        assertEquals(2, saved.size());
        for (LoginActivity activity : saved) {
            assertFalse(Boolean.TRUE.equals(activity.getActiveSession()));
            assertNotNull(activity.getLogoutTime());
        }
    }

    @Test
    void logoutIsIdempotentWhenNoActiveSession() {
        UUID userId = UUID.randomUUID();
        when(loginActivityRepository.findByUserIdAndActiveSessionTrue(userId))
                .thenReturn(List.of());

        profileService.logout(userId);

        verify(loginActivityRepository, never()).saveAll(org.mockito.ArgumentMatchers.any());
        verify(loginActivityRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
