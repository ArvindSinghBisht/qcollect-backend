package com.example.qcollect.submission.service;

import com.example.qcollect.submission.dto.SubmissionResponse;
import com.example.qcollect.submission.entity.Submission;
import com.example.qcollect.submission.enums.SubmissionStatus;
import com.example.qcollect.submission.mapper.SubmissionMapper;
import com.example.qcollect.submission.repository.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubmissionReviewedServiceTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private SubmissionMapper submissionMapper;

    @InjectMocks
    private SubmissionServiceImpl submissionService;

    @Test
    void returnsApprovedAndRejectedForQualityCheckerNewestFirst() {
        UUID qcId = UUID.fromString("2e6e07ad-6308-4a5d-ad31-33647ac19d05");

        Submission older = new Submission();
        older.setId(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"));
        older.setStatus(SubmissionStatus.APPROVED);
        older.setCheckedAt(LocalDateTime.of(2026, 12, 1, 10, 0));

        Submission newer = new Submission();
        newer.setId(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"));
        newer.setStatus(SubmissionStatus.REJECTED);
        newer.setCheckedAt(LocalDateTime.of(2026, 12, 5, 10, 0));

        when(submissionRepository.findByQualityChecker_IdAndStatusInAndDeletedFalse(
                eq(qcId),
                eq(List.of(SubmissionStatus.APPROVED, SubmissionStatus.REJECTED))))
                .thenReturn(List.of(older, newer));

        when(submissionMapper.toResponse(newer)).thenReturn(
                SubmissionResponse.builder()
                        .id(newer.getId())
                        .status(SubmissionStatus.REJECTED)
                        .build());
        when(submissionMapper.toResponse(older)).thenReturn(
                SubmissionResponse.builder()
                        .id(older.getId())
                        .status(SubmissionStatus.APPROVED)
                        .build());

        List<SubmissionResponse> result =
                submissionService.getReviewedSubmissionsForQualityChecker(qcId);

        assertEquals(2, result.size());
        assertEquals(SubmissionStatus.REJECTED, result.get(0).getStatus());
        assertEquals(SubmissionStatus.APPROVED, result.get(1).getStatus());
        verify(submissionRepository).findByQualityChecker_IdAndStatusInAndDeletedFalse(
                eq(qcId),
                eq(List.of(SubmissionStatus.APPROVED, SubmissionStatus.REJECTED)));
    }
}
