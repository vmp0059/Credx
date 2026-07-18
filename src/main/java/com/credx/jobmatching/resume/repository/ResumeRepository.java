package com.credx.jobmatching.resume.repository;

import com.credx.jobmatching.resume.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ResumeRepository extends JpaRepository<Resume, UUID> {

    List<Resume> findByStudentIdOrderByUploadedAtDesc(UUID studentId);
}
