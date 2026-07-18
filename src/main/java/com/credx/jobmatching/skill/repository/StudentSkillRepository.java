package com.credx.jobmatching.skill.repository;

import com.credx.jobmatching.skill.entity.StudentSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentSkillRepository extends JpaRepository<StudentSkill, UUID> {

    @Query("select ss from StudentSkill ss join fetch ss.skill where ss.student.id = :studentId order by ss.skill.name asc")
    List<StudentSkill> findByStudentIdOrderBySkill_NameAsc(@Param("studentId") UUID studentId);

    @Query("select ss from StudentSkill ss where ss.student.id = :studentId and ss.skill.id = :skillId")
    Optional<StudentSkill> findByStudentIdAndSkillId(@Param("studentId") UUID studentId, @Param("skillId") UUID skillId);

    @Modifying
    @Query("delete from StudentSkill ss where ss.student.id = :studentId and ss.skill.id = :skillId")
    void deleteByStudentIdAndSkillId(@Param("studentId") UUID studentId, @Param("skillId") UUID skillId);

    @Modifying
    @Query("delete from StudentSkill ss where ss.student.id = :studentId")
    void deleteByStudentId(@Param("studentId") UUID studentId);
}
