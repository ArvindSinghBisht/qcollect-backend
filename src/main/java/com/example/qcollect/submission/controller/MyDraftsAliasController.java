package com.example.qcollect.submission.controller;

import com.example.qcollect.auth.security.CustomUserDetails;
import com.example.qcollect.common.dto.ApiResponse;
import com.example.qcollect.submission.dto.SubmissionResponse;
import com.example.qcollect.submission.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Alias for clients that call {@code GET /my/drafts} instead of
 * {@code GET /submissions/my/drafts}.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/my")
public class MyDraftsAliasController {

    private final SubmissionService submissionService;

    @GetMapping("/drafts")
    public ApiResponse<List<SubmissionResponse>> getMyDrafts(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        UUID loggedInUserId = userDetails.getUserId();

        return ApiResponse.<List<SubmissionResponse>>builder()
                .success(true)
                .message("My draft submissions fetched successfully")
                .data(submissionService.getMyDraftSubmissions(loggedInUserId))
                .build();
    }
}
