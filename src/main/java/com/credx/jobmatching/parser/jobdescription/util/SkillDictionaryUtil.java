package com.credx.jobmatching.parser.jobdescription.util;

import com.credx.jobmatching.parser.shared.skill.util.SkillDictionaryMatchingUtil;

import java.util.List;

/**
 * Skill dictionary for job description parsing.
 *
 * Note: This class now delegates to the shared skill matcher which supports
 * technology-name normalization (e.g., REST APIs/REST API -> REST_API).
 */
public final class SkillDictionaryUtil {

    private SkillDictionaryUtil() {
    }

    public static List<String> extractSkills(String normalizedJobText) {
        return SkillDictionaryMatchingUtil.extractSkills(normalizedJobText);
    }
}


