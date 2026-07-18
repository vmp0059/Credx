package com.credx.jobmatching.employer.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record EmployerResponse(
        UUID id,
        UUID userId,
        String email,
        String companyName,
        String companyWebsite,
        String companyLocation,
        String industry,
        String contactPerson,
        String companyDescription,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
