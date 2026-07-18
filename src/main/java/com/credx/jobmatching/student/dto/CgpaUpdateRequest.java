package com.credx.jobmatching.student.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CgpaUpdateRequest(
        @NotNull(message = "CGPA is required")
        @DecimalMin(value = "0.00", message = "CGPA cannot be negative")
        @DecimalMax(value = "10.00", message = "CGPA cannot exceed 10")
        BigDecimal cgpa
) {
}
