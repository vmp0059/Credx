package com.credx.jobmatching.parser.shared.skill.util;

import com.credx.jobmatching.parser.shared.skill.dto.SkillDictionaryEntry;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Shared matching utility used by both JobDescription and Resume parsers.
 *
 * Matching approach:
 * - Input text should already be normalized to lowercase (done by each parser's normalization).
 * - For phrase synonyms: substring match.
 * - For single tokens: use boundary-aware regex:
 *   (?:^|\\W) + token + (?:$|\\W)
 *
 * Token normalization:
 * - Synonyms are normalized with TechnologyNameNormalizer so "REST APIs" becomes "rest_apis".
 * - The normalized input text is expected to contain the normalized underscore form.
 */
public final class SkillDictionaryMatchingUtil {

    private SkillDictionaryMatchingUtil() {
    }

    // Minimal shared dictionary (extend as needed).
    private static final List<SkillDictionaryEntry> DICTIONARY = List.of(
            new SkillDictionaryEntry("javascript", List.of("javascript", "js", "ecmascript")),
            new SkillDictionaryEntry("rest_api", List.of("rest api", "restful", "rest apis", "rest apis", "rest apis")),
            new SkillDictionaryEntry("node_js", List.of("node", "node.js", "nodejs")),
            new SkillDictionaryEntry("spring_boot", List.of("spring boot", "springboot", "spring"))
    );

    /**
     * Extract canonical skills from normalized job/resume text.
     */
    public static List<String> extractSkills(String normalizedText) {
        if (normalizedText == null || normalizedText.isBlank()) {
            return List.of();
        }

        Set<String> found = new LinkedHashSet<>();

        // We try to match against both raw and underscore-normalized forms.
        String text = normalizedText;
        String textUnderscore = normalizedText.replaceAll("\\s+", "_");

        for (SkillDictionaryEntry entry : DICTIONARY) {
            String canonical = entry.canonical();
            for (String synonym : entry.synonyms()) {
                String normalizedSyn = TechnologyNameNormalizer.normalizeToken(synonym);

                if (normalizedSyn.isBlank()) {
                    continue;
                }

                if (normalizedSyn.contains("_")) {
                    // Phrase synonym -> substring match on underscore-normalized text.
                    if (textUnderscore.contains(normalizedSyn)) {
                        found.add(canonical);
                        break;
                    }
                } else {
                    // Token synonym -> boundary-aware regex.
                    String escaped = Pattern.quote(normalizedSyn);
                    if (text.matches("(?s).*(?:^|\\W)" + escaped + "(?:$|\\W).*")
                            || textUnderscore.matches("(?s).*(?:^|\\W)" + escaped + "(?:$|\\W).*")) {
                        found.add(canonical);
                        break;
                    }
                }
            }
        }

        return List.copyOf(found);
    }
}

