package com.credx.jobmatching.student.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record StudentProfileRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 150, message = "Full name cannot exceed 150 characters")
        String fullName,

        @Size(max = 20, message = "Phone cannot exceed 20 characters")
        String phone,

        @Size(max = 150, message = "Location cannot exceed 150 characters")
        String location,

        @Size(max = 150, message = "Degree cannot exceed 150 characters")
        String degree,

        @Size(max = 150, message = "University cannot exceed 150 characters")
        String university,

        @Min(value = 1950, message = "Graduation year must be valid")
        @Max(value = 2100, message = "Graduation year must be valid")
        Integer graduationYear,

        @DecimalMin(value = "0.00", message = "CGPA cannot be negative")
        @DecimalMax(value = "10.00", message = "CGPA cannot exceed 10")
        BigDecimal cgpa,

        @DecimalMin(value = "0.00", message = "Experience cannot be negative")
        @DecimalMax(value = "60.00", message = "Experience cannot exceed 60 years")
        BigDecimal experienceYears,

        @Size(max = 150, message = "Preferred role cannot exceed 150 characters")
        String preferredRole,

        @Size(max = 150, message = "Preferred location cannot exceed 150 characters")
        String preferredLocation,

        @Pattern(regexp = "^$|^(https?://)?(www\\.)?github\\.com/.+$", message = "GitHub URL must be valid")
        String githubUrl,

        @Pattern(regexp = "^$|^(https?://)?(www\\.)?linkedin\\.com/.+$", message = "LinkedIn URL must be valid")
        String linkedinUrl,

        @Size(max = 2000, message = "Profile summary cannot exceed 2000 characters")
        String profileSummary
) {
}
