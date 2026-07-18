package com.credx.jobmatching.job.repository;

import com.credx.jobmatching.common.enums.JobStatus;
import com.credx.jobmatching.job.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID> {

    List<Job> findByStatusOrderByPostedAtDesc(JobStatus status);

    List<Job> findByEmployerIdOrderByPostedAtDesc(UUID employerId);

    Optional<Job> findByIdAndEmployerId(UUID id, UUID employerId);

    Optional<Job> findByGreenhouseJobId(String greenhouseJobId);

    boolean existsByGreenhouseJobId(String greenhouseJobId);
}
