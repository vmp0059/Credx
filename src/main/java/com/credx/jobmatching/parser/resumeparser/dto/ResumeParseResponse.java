package com.credx.jobmatching.parser.resumeparser.dto;

import java.util.List;

/**
 * Structured output extracted from a resume.
 */
public record ResumeParseResponse(
        List<String> skills,
        List<String> projects,
        String experience,
        String education,
        String cgpa,
        List<String> certifications,
        String requirements
) {
}

