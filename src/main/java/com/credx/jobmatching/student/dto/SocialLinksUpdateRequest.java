package com.credx.jobmatching.student.dto;

import jakarta.validation.constraints.Pattern;

public record SocialLinksUpdateRequest(
        @Pattern(regexp = "^$|^(https?://)?(www\\.)?github\\.com/.+$", message = "GitHub URL must be valid")
        String githubUrl,

        @Pattern(regexp = "^$|^(https?://)?(www\\.)?linkedin\\.com/.+$", message = "LinkedIn URL must be valid")
        String linkedinUrl
) {
}
