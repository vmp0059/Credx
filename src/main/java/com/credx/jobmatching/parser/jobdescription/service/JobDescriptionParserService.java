package com.credx.jobmatching.parser.jobdescription.service;

import com.credx.jobmatching.parser.jobdescription.dto.JobDescriptionParseResponse;
import com.credx.jobmatching.parser.jobdescription.util.RegexUtil;
import com.credx.jobmatching.parser.jobdescription.util.SkillDictionaryUtil;
import com.credx.jobmatching.parser.jobdescription.util.TextNormalizationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;

@Service
@RequiredArgsConstructor
public class JobDescriptionParserService {

    public JobDescriptionParseResponse parse(String rawText) {
        String normalized = TextNormalizationUtil.normalize(rawText);
        String cleaned = TextNormalizationUtil.cleanUnnecessaryText(normalized);

        List<String> skills = SkillDictionaryUtil.extractSkills(cleaned);

        String experience = extractExperience(cleaned);
        String education = extractEducation(cleaned);
        String degree = extractDegree(cleaned, education);
        String location = extractLocation(cleaned);
        String employmentType = extractEmploymentType(cleaned);
        String workAuthorization = extractWorkAuthorization(cleaned);

        return new JobDescriptionParseResponse(
                skills,
                experience,
                education,
                degree,
                location,
                employmentType,
                workAuthorization
        );
    }

    private String extractLocation(String text) {
        Matcher m = RegexUtil.LOCATION_PATTERN.matcher(text);
        if (m.find()) {
            return cleanupCaptured(m.group(1));
        }

        // Fallback: try common pattern like "remote" or "hybrid" alone.
        if (text.contains("remote")) {
            return "remote";
        }
        if (text.contains("hybrid")) {
            return "hybrid";
        }

        return null;
    }

    private String extractEmploymentType(String text) {
        Matcher m = RegexUtil.EMPLOYMENT_TYPE_PATTERN.matcher(text);
        if (m.find()) {
            return cleanupCaptured(m.group(1));
        }
        return null;
    }

    private String extractWorkAuthorization(String text) {
        Matcher m = RegexUtil.WORK_AUTH_PATTERN.matcher(text);
        if (m.find()) {
            String captured = m.group(1);
            captured = captured.replaceAll("\\s+", " ").trim();

            // Normalize common phrases
            if (captured.contains("authorization") && !captured.contains("work")) {
                return "work authorization: " + captured;
            }
            return cleanupCaptured(captured);
        }
        return null;
    }

    private String extractEducation(String text) {
        Matcher m = RegexUtil.EDUCATION_BLOCK_PATTERN.matcher(text);
        if (m.find()) {
            // Keep education block concise; avoid returning massive payload.
            String captured = m.group(1);
            captured = captured.replaceAll("\\s+", " ").trim();
            if (captured.length() > 1000) {
                captured = captured.substring(0, 1000).trim() + "...";
            }
            return captured;
        }
        return null;
    }

    private String extractDegree(String text, String educationBlock) {
        // Degree often appears inside education/requirements.
        Matcher m = RegexUtil.DEGREE_PATTERN.matcher(educationBlock != null ? educationBlock : text);
        if (m.find()) {
            return cleanupCaptured(m.group(0));
        }
        return null;
    }

    private String extractExperience(String text) {
        // Prefer range match.
        Matcher range = RegexUtil.EXPERIENCE_RANGE_PATTERN.matcher(text);
        if (range.find()) {
            return cleanupCaptured(range.group(0));
        }

        Matcher years = RegexUtil.EXPERIENCE_YEARS_PATTERN.matcher(text);
        if (years.find()) {
            return cleanupCaptured(years.group(0));
        }

        return null;
    }

    private String cleanupCaptured(String value) {
        if (value == null) {
            return null;
        }
        String cleaned = value.replaceAll("\\s+", " ").trim();
        // Normalize: remove trailing punctuation.
        cleaned = cleaned.replaceAll("[\\s,;:.]+$", "");
        // Ensure non-empty
        if (cleaned.isBlank()) {
            return null;
        }
        // Use original style (lowercase normalization already done)
        return cleaned.toLowerCase(Locale.ROOT);
    }
}

