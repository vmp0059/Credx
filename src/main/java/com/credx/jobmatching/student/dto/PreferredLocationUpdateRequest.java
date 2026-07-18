package com.credx.jobmatching.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PreferredLocationUpdateRequest(
        @NotBlank(message = "Preferred location is required")
        @Size(max = 150, message = "Preferred location cannot exceed 150 characters")
        String preferredLocation
) {
}
