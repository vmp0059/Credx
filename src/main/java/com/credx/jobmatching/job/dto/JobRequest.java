package com.credx.jobmatching.job.dto;

import com.credx.jobmatching.common.enums.JobStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record JobRequest(
        @NotBlank(message = "Job title is required")
        @Size(max = 200, message = "Job title cannot exceed 200 characters")
        String title,

        @Size(max = 150, message = "Location cannot exceed 150 characters")
        String location,

        @Size(max = 50, message = "Employment type cannot exceed 50 characters")
        String employmentType,

        @DecimalMin(value = "0.00", message = "Minimum experience cannot be negative")
        @DecimalMax(value = "60.00", message = "Minimum experience cannot exceed 60 years")
        BigDecimal minExperienceYears,

        @Size(max = 150, message = "Degree required cannot exceed 150 characters")
        String degreeRequired,

        @NotBlank(message = "Job description is required")
        @Size(max = 10000, message = "Job description cannot exceed 10000 characters")
        String description,

        @Pattern(regexp = "^$|^https?://.+$", message = "Apply URL must be a valid URL")
        String applyUrl,

        JobStatus status
) {
}
