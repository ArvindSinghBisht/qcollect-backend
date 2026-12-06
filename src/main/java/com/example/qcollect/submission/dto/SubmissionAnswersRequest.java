package com.example.qcollect.submission.dto;

import com.example.qcollect.common.jackson.JsonStringOrObjectDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionAnswersRequest {

    @NotBlank(message = "Answers JSON is required.")
    @JsonDeserialize(using = JsonStringOrObjectDeserializer.class)
    private String answersJson;

}