package com.example.qcollect.submission.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regression: FE (and some clients) POST/PUT {@code answersJson} as a nested object;
 * string bodies already worked. Both shapes must deserialize without a 500.
 */
class SubmissionAnswersJsonDeserializationTest {

    private static ObjectMapper mapper;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        mapper = new ObjectMapper();
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void acceptsAnswersJsonAsNestedObject() throws Exception {
        SubmissionAnswersRequest request = mapper.readValue(
                """
                {"answersJson":{"q1":"hello","nested":{"ok":true}}}
                """,
                SubmissionAnswersRequest.class);

        Set<ConstraintViolation<SubmissionAnswersRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty(), violations.toString());
        assertEquals("{\"q1\":\"hello\",\"nested\":{\"ok\":true}}", request.getAnswersJson());
    }

    @Test
    void acceptsAnswersJsonAsString() throws Exception {
        SubmissionAnswersRequest request = mapper.readValue(
                """
                {"answersJson":"{\\"q1\\":\\"hello\\"}"}
                """,
                SubmissionAnswersRequest.class);

        Set<ConstraintViolation<SubmissionAnswersRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty(), violations.toString());
        assertEquals("{\"q1\":\"hello\"}", request.getAnswersJson());
    }

    @Test
    void blankAnswersJsonStillFailsValidation() throws Exception {
        SubmissionAnswersRequest request = mapper.readValue(
                """
                {"answersJson":"   "}
                """,
                SubmissionAnswersRequest.class);

        boolean answersViolation = validator.validate(request).stream()
                .anyMatch(v -> "answersJson".equals(v.getPropertyPath().toString()));
        assertTrue(answersViolation);
    }
}
