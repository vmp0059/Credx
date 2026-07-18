package com.credx.jobmatching.job.dto;

import com.credx.jobmatching.common.enums.JobSource;
import com.credx.jobmatching.common.enums.JobStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record JobResponse(
        UUID id,
        UUID employerId,
        String title,
        String companyName,
        String location,
        String employmentType,
        BigDecimal minExperienceYears,
        String degreeRequired,
        String description,
        String applyUrl,
        JobSource source,
        JobStatus status,
        LocalDateTime postedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
