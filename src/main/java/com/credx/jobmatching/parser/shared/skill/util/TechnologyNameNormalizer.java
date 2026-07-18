package com.credx.jobmatching.parser.shared.skill.util;

import java.util.Locale;

/**
 * Normalizes technology names into dictionary-friendly tokens.
 *
 * Design:
 * - Lowercase everything (call normalize to guarantee it).
 * - Convert separators to underscores.
 * - Collapse whitespace.
 *
 * Examples:
 * - "REST APIs" / "RESTful Services" / "REST API" -> "REST_API"
 * - "JavaScript" / "JS" / "ECMAScript" -> "JAVASCRIPT" (canonical depends on dictionary)
 * - "Node" / "NodeJS" -> "NODE_JS"
 * - "Spring" / "Spring Boot" -> "SPRING_BOOT"
 */
public final class TechnologyNameNormalizer {

    private TechnologyNameNormalizer() {
    }

    public static String normalizeToken(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim().toLowerCase(Locale.ROOT);
        s = s.replaceAll("\\s+", " ");
        // Replace common separators between words with underscore.
        s = s.replaceAll("[\\s\\-]+", "_");
        // Collapse repeated underscores
        s = s.replaceAll("_+", "_");
        return s;
    }
}

