package com.credx.jobmatching.parser.resumeparser.util;

import java.util.regex.Pattern;

/**
 * Regex patterns for resume parsing.
 *
 * Every regex constant includes a Javadoc explanation.
 */
public final class RegexUtil {

    private RegexUtil() {
    }

    /**
     * CGPA capture.
     *
     * Regex: \b(\d(?:\.\d{1,2})?)\s*(?:cgpa|gpa)\b
     *
     * Explanation:
     * - \b boundaries reduce false matches.
     * - (\d(?:\.\d{1,2})?) captures 1 digit or decimal like 8.5 or 10.00.
     * - \s* allows spacing.
     * - (?:cgpa|gpa) matches the label.
     */
    public static final Pattern CGPA_PATTERN = Pattern.compile(
            "\\b(\\d(?:\\.\\d{1,2})?)\\s*(?:cgpa|gpa)\\b",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Education capture.
     *
     * Regex: (?:education|academic qualification|academics)\s*[:\-]?(.{0,1200})
     *
     * Explanation:
     * - Finds education-like headings.
     * - Captures up to 1200 chars after the heading.
     */
    public static final Pattern EDUCATION_BLOCK_PATTERN = Pattern.compile(
            "(?:education|academic qualification|academics)\\s*[:\\-]?(.{0,1200})",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    /**
     * Experience capture (years style).
     *
     * Regex: (\d{1,2})\+?\s*(?:years|yrs)\b.{0,80}
     *
     * Explanation:
     * - Captures numeric years.
     * - Supports plus sign like 3+ years.
     * - Captures limited trailing context.
     */
    public static final Pattern EXPERIENCE_YEARS_PATTERN = Pattern.compile(
            "(\\d{1,2})\\+?\\s*(?:years|yrs)\\b.{0,80}",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Certifications capture.
     *
     * Regex: (?:certification|certifications|courses)\s*[:\-]?(.{0,1000})
     *
     * Explanation:
     * - Captures a block of certification section after heading.
     */
    public static final Pattern CERTIFICATIONS_BLOCK_PATTERN = Pattern.compile(
            "(?:certification|certifications|courses)\\s*[:\\-]?(.{0,1000})",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    /**
     * Requirements section (for resume “requirements” often lists key skills).
     *
     * Regex: (?:summary|requirements|key skills)\s*[:\-]?(.{0,1200})
     *
     * Explanation:
     * - Looks for resume headings and captures a bounded block.
     */
    public static final Pattern REQUIREMENTS_BLOCK_PATTERN = Pattern.compile(
            "(?:summary|requirements|key skills)\\s*[:\\-]?(.{0,1200})",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    /**
     * Projects capture.
     *
     * Regex: (?:projects?|project experience)\s*[:\-]?(.{0,1500})
     *
     * Explanation:
     * - Captures project section bounded by length.
     */
    public static final Pattern PROJECTS_BLOCK_PATTERN = Pattern.compile(
            "(?:projects?|project experience)\\s*[:\\-]?(.{0,1500})",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
}

