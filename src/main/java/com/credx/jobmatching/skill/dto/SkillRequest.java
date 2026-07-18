package com.credx.jobmatching.skill.dto;

import com.credx.jobmatching.common.enums.SkillProficiency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SkillRequest(
        @NotBlank(message = "Skill name is required")
        @Size(max = 100, message = "Skill name cannot exceed 100 characters")
        String name,

        @Size(max = 100, message = "Skill category cannot exceed 100 characters")
        String category,

        @NotNull(message = "Skill proficiency is required")
        SkillProficiency proficiency
) {
}
