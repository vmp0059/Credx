package com.credx.jobmatching.parser.shared.skill.util;

/**
 * Utility wrapper for normalizing technology names into dictionary tokens.
 *
 * Exists to keep parsing code clean and to document intended usage.
 */
public final class SkillDictionaryNormalizerUtil {

    private SkillDictionaryNormalizerUtil() {
    }

    /**
     * Normalizes a free-text technology/synonym to a token that can be matched.
     */
    public static String normalizeTechnology(String raw) {
        return TechnologyNameNormalizer.normalizeToken(raw);
    }
}

