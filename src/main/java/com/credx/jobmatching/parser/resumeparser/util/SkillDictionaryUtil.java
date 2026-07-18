package com.credx.jobmatching.parser.resumeparser.util;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Skill dictionary for resume parsing.
 *
 * Uses canonical skills with synonyms and regex boundary heuristics.
 */
public final class SkillDictionaryUtil {

    private SkillDictionaryUtil() {
    }

    private static final Map<String, List<String>> DICTIONARY = new LinkedHashMap<>();

    static {
        DICTIONARY.put("java", List.of("java"));
        DICTIONARY.put("python", List.of("python"));
        DICTIONARY.put("javascript", List.of("javascript", "js"));
        DICTIONARY.put("typescript", List.of("typescript", "ts"));
        DICTIONARY.put("sql", List.of("sql"));

        DICTIONARY.put("spring", List.of("spring", "spring boot", "springboot"));
        DICTIONARY.put("hibernate", List.of("hibernate"));

        DICTIONARY.put("react", List.of("react"));
        DICTIONARY.put("node.js", List.of("node.js", "node"));

        DICTIONARY.put("docker", List.of("docker"));
        DICTIONARY.put("kubernetes", List.of("kubernetes", "k8s"));

        DICTIONARY.put("postgresql", List.of("postgres", "postgresql"));
        DICTIONARY.put("mysql", List.of("mysql"));
        DICTIONARY.put("mongodb", List.of("mongodb"));
        DICTIONARY.put("redis", List.of("redis"));

        DICTIONARY.put("rest", List.of("rest", "rest api", "restful"));
        DICTIONARY.put("microservices", List.of("microservices"));
        DICTIONARY.put("aws", List.of("aws"));
    }

    public static List<String> extractSkills(String normalizedText) {
        if (normalizedText == null || normalizedText.isBlank()) {
            return List.of();
        }

        Set<String> found = new LinkedHashSet<>();

        for (Map.Entry<String, List<String>> e : DICTIONARY.entrySet()) {
            String canonical = e.getKey();
            for (String synonym : e.getValue()) {
                if (contains(normalizedText, synonym)) {
                    found.add(canonical);
                    break;
                }
            }
        }

        return List.copyOf(found);
    }

    private static boolean contains(String text, String synonym) {
        String s = synonym.toLowerCase(Locale.ROOT);
        if (s.contains(" ")) {
            return text.contains(s);
        }
        String escaped = Pattern.quote(s);
        // (?s) allows dotall; (?i) not needed since text is normalized.
        return text.matches("(?s).*(?:^|\\W)" + escaped + "(?:$|\\W).*");
    }
}

