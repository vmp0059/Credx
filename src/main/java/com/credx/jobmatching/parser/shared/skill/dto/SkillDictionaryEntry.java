package com.credx.jobmatching.parser.shared.skill.dto;

import java.util.List;

/**
 * Dictionary entry mapping a canonical skill name to many synonyms.
 */
public record SkillDictionaryEntry(
        String canonical,
        List<String> synonyms
) {
}

