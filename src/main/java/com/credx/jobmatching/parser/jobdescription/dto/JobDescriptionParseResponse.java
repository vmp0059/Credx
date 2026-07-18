package com.credx.jobmatching.parser.jobdescription.dto;

import java.util.List;

/**
 * Structured output extracted from a raw job description using regex + skill dictionary.
 */
public record JobDescriptionParseResponse(
        List<String> skills,
        String experience,
        String education,
        String degree,
        String location,
        String employmentType,
        String workAuthorization
) {
}

