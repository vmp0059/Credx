package com.credx.jobmatching.matching.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * A single ranked job match for a student, carrying the overall Match Score
 * together with the four explainable sub-scores that produced it.
 * Every value is computed in-process by {@code MatchingService} — no external API.
 */
@Builder
public record MatchResponse(
        UUID jobId,
        String title,
        String companyName,
        String location,
        String employmentType,
        BigDecimal minExperienceYears,
        String degreeRequired,
        String description,
        String applyUrl,
        boolean remote,
        int matchScore,
        int skillScore,
        int roleScore,
        int locationScore,
        int experienceScore,
        List<String> matchedSkills,
        List<String> missingSkills,
        LocalDateTime postedAt
) {
}
