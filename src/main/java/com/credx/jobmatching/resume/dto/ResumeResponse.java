package com.credx.jobmatching.resume.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ResumeResponse(
        UUID id,
        String fileName,
        String fileUrl,
        LocalDateTime uploadedAt
) {
}
