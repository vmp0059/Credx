package com.credx.jobmatching.skill.repository;

import com.credx.jobmatching.skill.entity.JobSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JobSkillRepository extends JpaRepository<JobSkill, UUID> {
}
