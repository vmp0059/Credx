package com.credx.jobmatching.parser.jobdescription.util;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Normalization helpers to improve regex matching reliability.
 */
public final class TextNormalizationUtil {

    private TextNormalizationUtil() {
    }

    /**
     * Normalizes text for extraction:
     * - Unicode normalization (NFKC)
     * - Converts to lower case
     * - Collapses whitespace
     */
    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFKC);
        normalized = normalized.toLowerCase(Locale.ROOT);
        normalized = normalized.replaceAll("\\s+", " ").trim();
        return normalized;
    }

    /**
     * Removes boilerplate-like content that can interfere with extraction.
     */
    public static String cleanUnnecessaryText(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }

        String cleaned = input;

        // Remove common headings/garbage.
        cleaned = cleaned.replaceAll("(?i)\b(job description|responsibilities|requirements|qualifications|about the role)\b", " ");

        // Remove excessive punctuation groups.
        cleaned = cleaned.replaceAll("[\u2013\u2014]", "-"); // normalize dashes
        cleaned = cleaned.replaceAll("\\s+", " ").trim();

        return cleaned;
    }
}

