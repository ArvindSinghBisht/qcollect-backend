package com.example.qcollect.submission.service;

import com.example.qcollect.form.entity.Form;
import com.example.qcollect.submission.dto.SubmissionResponse;
import com.example.qcollect.submission.entity.Submission;
import com.example.qcollect.submission.enums.SubmissionStatus;
import com.example.qcollect.submission.mapper.SubmissionMapper;
import com.example.qcollect.submission.repository.SubmissionRepository;
import com.example.qcollect.user.entity.User;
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
class SubmissionMyDraftsServiceTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private SubmissionMapper submissionMapper;

    @InjectMocks
    private SubmissionServiceImpl submissionService;

    @Test
    void getMyDraftSubmissionsFiltersToDraftOnly() {
        UUID userId = UUID.randomUUID();

        Submission draft = submission(SubmissionStatus.DRAFT);
        Submission submitted = submission(SubmissionStatus.SUBMITTED);

        when(submissionRepository.findByAccessor_IdAndDeletedFalseOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(draft, submitted));

        SubmissionResponse draftResponse = SubmissionResponse.builder()
                .id(draft.getId())
                .status(SubmissionStatus.DRAFT)
                .formName("Road Site Check")
                .accessorName("Form Tester")
                .build();
        when(submissionMapper.toResponse(draft)).thenReturn(draftResponse);

        List<SubmissionResponse> result = submissionService.getMyDraftSubmissions(userId);

        assertEquals(1, result.size());
        assertEquals(SubmissionStatus.DRAFT, result.get(0).getStatus());
        assertEquals("Road Site Check", result.get(0).getFormName());
    }

    private static Submission submission(SubmissionStatus status) {
        Form form = new Form();
        form.setId(UUID.randomUUID());
        form.setName("Road Site Check");

        User accessor = new User();
        accessor.setId(UUID.randomUUID());
        accessor.setFirstName("Form");
        accessor.setLastName("Tester");
        accessor.setEmail("acc@example.com");

        Submission submission = new Submission();
        submission.setId(UUID.randomUUID());
        submission.setForm(form);
        submission.setAccessor(accessor);
        submission.setStatus(status);
        return submission;
    }
}
