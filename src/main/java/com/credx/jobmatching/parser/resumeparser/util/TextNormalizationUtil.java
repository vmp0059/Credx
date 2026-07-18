package com.credx.jobmatching.parser.resumeparser.util;

import java.text.Normalizer;
import java.util.Locale;

public final class TextNormalizationUtil {

    private TextNormalizationUtil() {
    }

    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFKC);
        normalized = normalized.toLowerCase(Locale.ROOT);
        normalized = normalized.replaceAll("\\s+", " ").trim();
        return normalized;
    }

    public static String cleanUnnecessaryText(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }

        String cleaned = input;

        // Normalize bullets/dashes.
        cleaned = cleaned.replaceAll("[\u2022\u2023\u2043]", " ");
        cleaned = cleaned.replaceAll("[\u2013\u2014]", "-");

        // Remove common noise tokens.
        cleaned = cleaned.replaceAll("(?i)\bdownload\\b|(?i)\bresume\\b", " ");
        cleaned = cleaned.replaceAll("\\s+", " ").trim();

        return cleaned;
    }
}

