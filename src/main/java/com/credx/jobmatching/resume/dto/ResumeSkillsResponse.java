package com.credx.jobmatching.resume.dto;

import java.util.List;

/**
 * Skills detected locally from an uploaded résumé (PDF or plain text).
 * Extraction runs in-process via Apache PDFBox + the local {@code SkillCatalog}
 * — no external or AI API is contacted.
 */
public record ResumeSkillsResponse(
        String fileName,
        int count,
        List<String> skills
) {
}
