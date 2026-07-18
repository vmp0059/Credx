package com.credx.jobmatching.skill.dto;

import com.credx.jobmatching.common.enums.SkillProficiency;
import com.credx.jobmatching.common.enums.SkillSource;

import java.util.UUID;

public record SkillResponse(
        UUID id,
        String name,
        String category,
        SkillProficiency proficiency,
        SkillSource source
) {
}
