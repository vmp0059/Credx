package com.credx.jobmatching.application.repository;

import com.credx.jobmatching.application.entity.SavedJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SavedJobRepository extends JpaRepository<SavedJob, UUID> {
}
