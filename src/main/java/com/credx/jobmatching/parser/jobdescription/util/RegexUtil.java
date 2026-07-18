package com.credx.jobmatching.parser.jobdescription.util;

import java.util.regex.Pattern;

/**
 * Central place for regex patterns used by the job description parser.
 *
 * IMPORTANT: Every regex is explained in the corresponding constant Javadoc.
 */
public final class RegexUtil {

    private RegexUtil() {
    }

    /**
     * Extract location.
     *
     * Regex: (?:\bin\b|@|location)\s*[:\-]?\s*([^\n,;()\u2022]+)
     *
     * Explanation:
     * - (?:\bin\b|@|location):
     *     Matches common prefixes like "in", "@", or "location".
     * - \s*[:\-]?\s*:
     *     Allows optional colon or dash separators around the location.
     * - ([^\n,;()\u2022]+):
     *     Captures a chunk until end-of-line or typical delimiters (comma/semicolon/paren/bullet).
     */
    public static final Pattern LOCATION_PATTERN = Pattern.compile(
            "(?:\\bin\\b|@|location)\\s*[:\\-]?\\s*([^\\n,;()\\u2022]+)",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Employment type.
     *
     * Regex: \\b(full\\s*time|part\\s*time|contract|temporary|internship|intern|commission|seasonal|freelance)\\b
     *
     * Explanation:
     * - \\b ... \\b : word boundaries to reduce false matches.
     * - full\\s*time / part\\s*time:
     *     Allows flexible spacing inside multi-word types.
     * - Enumerates common employment types.
     */
    public static final Pattern EMPLOYMENT_TYPE_PATTERN = Pattern.compile(
            "\\b(full\\s*time|part\\s*time|contract|temporary|internship|intern|commission|seasonal|freelance)\\b",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Work authorization / visa / eligibility.
     *
     * Regex includes common phrases:
     * - (?:work authorization|work\s+authorization|authorization|visa|employment\s+eligibility)
     * - then capture after colon or "required"
     *
     * Regex: (?:work\\s+authorization|employment\\s+eligibility|visa|authorized\\s+to\\s+work)(?:\\s+is\\s+)?(?:required)?\\s*[:\\-]?\\s*([^\\n;]+)
     *
     * Explanation:
     * - Uses a non-capturing group for labels.
     * - Allows optional words like "is" and "required".
     * - Captures the remainder of the line until ; or newline.
     */
    public static final Pattern WORK_AUTH_PATTERN = Pattern.compile(
            "(?:work\\s+authorization|employment\\s+eligibility|visa|authorized\\s+to\\s+work)(?:\\s+is\\s+)?(?:required)?\\s*[:\\-]?\\s*([^\\n;]+)",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Degree.
     *
     * Regex: \b(bachelor(?:'|’)?s?|master(?:'|’)?s?|phd|doctorate|associate)\\b(?:[^\n;]{0,80})
     *
     * Explanation:
     * - \b boundaries.
     * - Matches common degree words.
     * - Optionally captures a small context window (up to 80 chars) to include "in Computer Science".
     * - Conservative window avoids absorbing too much text.
     */
    public static final Pattern DEGREE_PATTERN = Pattern.compile(
            "\\b(bachelor(?:'|’)?s?|master(?:'|’)?s?|phd|doctorate|associate)\\b(?:[^\\n;]{0,80})?",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Education block.
     *
     * Regex:
     *   (?:education|requirements)\s*[:\\-]?\s*(.{0,1200})
     *
     * Explanation:
     * - Looks for headings "education" or "requirements".
     * - Captures up to 1200 chars after the heading to find degree terms.
     * - Non-greedy is intentionally not used to keep it simple; limit prevents runaway.
     */
    public static final Pattern EDUCATION_BLOCK_PATTERN = Pattern.compile(
            "(?:education|requirements)\\s*[:\\-]?\\s*(.{0,1200})",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    /**
     * Experience extraction.
     *
     * Regex:
     *   (?:\\b(\\d{1,2})\\+?\\s*(?:years|yrs)\\b)(?:[^\\n;]{0,60})
     *
     * Explanation:
     * - \d{1,2} captures years like 1..99.
     * - \\+? allows optional plus sign ("3+ years").
     * - (years|yrs) supports both spellings.
     * - Optional trailing context window up to 60 chars.
     */
    public static final Pattern EXPERIENCE_YEARS_PATTERN = Pattern.compile(
            "\\b(\\d{1,2})\\+?\\s*(?:years|yrs)\\b(?:[^\\n;]{0,60})?",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Experience extraction for "X to Y years".
     *
     * Regex:
     *   \b(\\d{1,2})\\s*(?:-|to)\\s*(\\d{1,2})\\s*(?:years|yrs)\b
     *
     * Explanation:
     * - Captures start year and end year.
     * - Supports dash or the word "to" as separator.
     */
    public static final Pattern EXPERIENCE_RANGE_PATTERN = Pattern.compile(
            "\\b(\\d{1,2})\\s*(?:-|to)\\s*(\\d{1,2})\\s*(?:years|yrs)\\b",
            Pattern.CASE_INSENSITIVE
    );
}

