package com.example.qcollect.submission.mapper;

import com.example.qcollect.form.entity.Form;
import com.example.qcollect.submission.dto.SubmissionResponse;
import com.example.qcollect.submission.entity.Submission;
import com.example.qcollect.submission.enums.SubmissionStatus;
import com.example.qcollect.user.entity.User;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SubmissionMapperNamesTest {

    private final SubmissionMapper mapper = new SubmissionMapper();

    @Test
    void toResponseIncludesFormNameAndAccessorName() {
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
        submission.setStatus(SubmissionStatus.SUBMITTED);
        submission.setRemarks("Looks good");

        SubmissionResponse response = mapper.toResponse(submission);

        assertEquals("Road Site Check", response.getFormName());
        assertEquals("Form Tester", response.getAccessorName());
        assertEquals(form.getId(), response.getFormId());
        assertEquals(accessor.getId(), response.getAccessorId());
        assertEquals("Looks good", response.getRemarks());
    }

    @Test
    void toResponseFallsBackToEmailWhenNameBlank() {
        Form form = new Form();
        form.setId(UUID.randomUUID());
        form.setName("Untitled");

        User accessor = new User();
        accessor.setId(UUID.randomUUID());
        accessor.setFirstName(" ");
        accessor.setLastName(null);
        accessor.setEmail("solo@example.com");

        Submission submission = new Submission();
        submission.setId(UUID.randomUUID());
        submission.setForm(form);
        submission.setAccessor(accessor);
        submission.setStatus(SubmissionStatus.DRAFT);

        SubmissionResponse response = mapper.toResponse(submission);

        assertEquals("solo@example.com", response.getAccessorName());
    }
}
