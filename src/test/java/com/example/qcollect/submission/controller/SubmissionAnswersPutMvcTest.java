package com.example.qcollect.submission.controller;

import com.example.qcollect.auth.security.CustomUserDetails;
import com.example.qcollect.common.dto.ApiResponse;
import com.example.qcollect.role.entity.Role;
import com.example.qcollect.submission.dto.SubmissionAnswersRequest;
import com.example.qcollect.submission.dto.SubmissionAnswersResponse;
import com.example.qcollect.submission.service.SubmissionService;
import com.example.qcollect.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubmissionAnswersPutMvcTest {

    @Mock
    private SubmissionService submissionService;

    @InjectMocks
    private SubmissionController submissionController;

    @Test
    void putAnswersDelegatesToSameSaveHandlerAsPost() {
        UUID userId = UUID.fromString("545f079b-bdad-4dcf-afe0-3bdd3fcb6d52");
        UUID submissionId = UUID.fromString("d039c1c2-96c9-4f2b-b696-898adcf3fc38");
        CustomUserDetails principal = principal(userId);

        SubmissionAnswersRequest request = new SubmissionAnswersRequest();
        request.setAnswersJson("{\"q1\":\"x\"}");

        doNothing().when(submissionService)
                .saveAnswers(eq(submissionId), any(SubmissionAnswersRequest.class), eq(userId));
        when(submissionService.getAnswers(submissionId))
                .thenReturn(SubmissionAnswersResponse.builder()
                        .submissionId(submissionId)
                        .answersJson("{\"q1\":\"x\"}")
                        .build());

        ApiResponse<SubmissionAnswersResponse> response =
                submissionController.saveAnswersPut(submissionId, request, principal);

        assertTrue(response.isSuccess());
        assertEquals(submissionId, response.getData().getSubmissionId());
        verify(submissionService).saveAnswers(eq(submissionId), any(SubmissionAnswersRequest.class), eq(userId));
    }

    private static CustomUserDetails principal(UUID userId) {
        Role role = new Role();
        role.setName("USER");

        User user = new User();
        user.setId(userId);
        user.setEmail("assessor@example.com");
        user.setPassword("x");
        user.setFirstName("Acc");
        user.setActive(true);
        user.setSystemRole(role);

        return new CustomUserDetails(user);
    }
}
