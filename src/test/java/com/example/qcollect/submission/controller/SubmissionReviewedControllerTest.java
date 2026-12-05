package com.example.qcollect.submission.controller;

import com.example.qcollect.auth.security.CustomUserDetails;
import com.example.qcollect.common.dto.ApiResponse;
import com.example.qcollect.role.entity.Role;
import com.example.qcollect.submission.dto.SubmissionResponse;
import com.example.qcollect.submission.enums.SubmissionStatus;
import com.example.qcollect.submission.service.SubmissionService;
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
class SubmissionReviewedControllerTest {

    @Mock
    private SubmissionService submissionService;

    @InjectMocks
    private SubmissionController submissionController;

    @Test
    void reviewedUsesUserIdNotEmailSubject() {
        UUID userId = UUID.fromString("2e6e07ad-6308-4a5d-ad31-33647ac19d05");
        CustomUserDetails principal = principal(userId, "qc.formtest@example.com");

        SubmissionResponse approved = SubmissionResponse.builder()
                .id(UUID.randomUUID())
                .status(SubmissionStatus.APPROVED)
                .build();
        when(submissionService.getReviewedSubmissionsForQualityChecker(userId))
                .thenReturn(List.of(approved));

        ApiResponse<List<SubmissionResponse>> response =
                submissionController.getReviewedForQualityChecker(principal);

        assertTrue(response.isSuccess());
        assertEquals(1, response.getData().size());
        assertEquals(SubmissionStatus.APPROVED, response.getData().get(0).getStatus());
        verify(submissionService).getReviewedSubmissionsForQualityChecker(userId);
    }

    private static CustomUserDetails principal(UUID userId, String email) {
        Role role = new Role();
        role.setName("USER");

        User user = new User();
        user.setId(userId);
        user.setEmail(email);
        user.setPassword("x");
        user.setFirstName("Quality");
        user.setActive(true);
        user.setSystemRole(role);

        return new CustomUserDetails(user);
    }
}
