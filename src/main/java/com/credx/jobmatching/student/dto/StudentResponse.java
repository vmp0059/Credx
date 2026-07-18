package com.credx.jobmatching.student.dto;

import com.credx.jobmatching.skill.dto.SkillResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record StudentResponse(
        UUID id,
        UUID userId,
        String email,
        String fullName,
        String phone,
        String location,
        String degree,
        String university,
        Integer graduationYear,
        BigDecimal cgpa,
        BigDecimal experienceYears,
        String preferredRole,
        String preferredLocation,
        String githubUrl,
        String linkedinUrl,
        String profileSummary,
        List<SkillResponse> skills,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
