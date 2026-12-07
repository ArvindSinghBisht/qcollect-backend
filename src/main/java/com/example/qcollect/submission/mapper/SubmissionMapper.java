package com.example.qcollect.submission.mapper;

import com.example.qcollect.submission.dto.SubmissionResponse;
import com.example.qcollect.submission.entity.Submission;
import com.example.qcollect.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class SubmissionMapper {

    public SubmissionResponse toResponse(Submission submission){

        return SubmissionResponse.builder()

                .id(submission.getId())

                .formId(submission.getForm().getId())

                .formName(submission.getForm().getName())

                .accessorId(submission.getAccessor().getId())

                .accessorName(displayName(submission.getAccessor()))

                .status(submission.getStatus())

                .latitude(submission.getLatitude())

                .longitude(submission.getLongitude())

                .remarks(submission.getRemarks())

                .submittedAt(submission.getSubmittedAt())

                .build();
    }

    private static String displayName(User user) {
        if (user == null) {
            return null;
        }

        String first = user.getFirstName() == null ? "" : user.getFirstName().trim();
        String last = user.getLastName() == null ? "" : user.getLastName().trim();
        String full = (first + " " + last).trim();

        if (!full.isEmpty()) {
            return full;
        }

        return user.getEmail();
    }

}