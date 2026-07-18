package com.credx.jobmatching.parser.jobdescription.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Incoming request payload for parsing a raw job description.
 */
public record JobDescriptionParseRequest(
        @NotBlank(message = "Raw job description text must be provided")
        @Size(max = 500000, message = "Job description text is too large")
        String rawText
) {
}

