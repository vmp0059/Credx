package com.credx.jobmatching.employer.dto;

import com.credx.jobmatching.common.enums.ApplicationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ApplicantResponse(
        UUID applicationId,
        ApplicationStatus status,
        BigDecimal matchScore,
        LocalDateTime appliedAt,
        UUID jobId,
        String jobTitle,
        UUID studentId,
        String studentName,
        String studentEmail,
        String degree,
        String university,
        BigDecimal cgpa,
        BigDecimal experienceYears,
        String preferredLocation,
        String githubUrl,
        String linkedinUrl
) {
}
