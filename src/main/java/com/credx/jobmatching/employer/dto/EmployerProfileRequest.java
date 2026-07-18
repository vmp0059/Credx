package com.credx.jobmatching.employer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EmployerProfileRequest(
        @NotBlank(message = "Company name is required")
        @Size(max = 200, message = "Company name cannot exceed 200 characters")
        String companyName,

        @Pattern(regexp = "^$|^https?://.+$", message = "Company website must be a valid URL")
        @Size(max = 255, message = "Company website cannot exceed 255 characters")
        String companyWebsite,

        @Size(max = 150, message = "Company location cannot exceed 150 characters")
        String companyLocation,

        @Size(max = 150, message = "Industry cannot exceed 150 characters")
        String industry,

        @Size(max = 150, message = "Contact person cannot exceed 150 characters")
        String contactPerson,

        @Size(max = 2000, message = "Company description cannot exceed 2000 characters")
        String companyDescription
) {
}
