package com.credx.jobmatching.application.repository;

import com.credx.jobmatching.application.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ApplicationRepository extends JpaRepository<Application, UUID> {

    @Query("""
            select a from Application a
            join fetch a.student s
            join fetch s.user
            join fetch a.job j
            where j.employer.id = :employerId
            order by a.appliedAt desc
            """)
    List<Application> findApplicantsByEmployerId(@Param("employerId") UUID employerId);

    @Query("""
            select a from Application a
            join fetch a.student s
            join fetch s.user
            join fetch a.job j
            where j.employer.id = :employerId and j.id = :jobId
            order by a.appliedAt desc
            """)
    List<Application> findApplicantsByEmployerIdAndJobId(
            @Param("employerId") UUID employerId,
            @Param("jobId") UUID jobId
    );
}
