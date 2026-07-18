package com.credx.jobmatching.student.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ExperienceUpdateRequest(
        @NotNull(message = "Experience is required")
        @DecimalMin(value = "0.00", message = "Experience cannot be negative")
        @DecimalMax(value = "60.00", message = "Experience cannot exceed 60 years")
        BigDecimal experienceYears
) {
}
