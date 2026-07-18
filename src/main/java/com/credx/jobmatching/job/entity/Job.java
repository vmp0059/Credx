package com.credx.jobmatching.job.entity;

import com.credx.jobmatching.common.enums.JobSource;
import com.credx.jobmatching.common.enums.JobStatus;
import com.credx.jobmatching.employer.entity.Employer;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employer_id")
    private Employer employer;

    @Column(name = "greenhouse_job_id", unique = true)
    private String greenhouseJobId;

    @Column(nullable = false)
    private String title;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    private String location;

    @Column(name = "employment_type")
    private String employmentType;

    @Column(name = "min_experience_years")
    private BigDecimal minExperienceYears;

    @Column(name = "degree_required")
    private String degreeRequired;

    @Column(nullable = false)
    private String description;

    @Column(name = "apply_url")
    private String applyUrl;

    @Enumerated(EnumType.STRING)
    private JobSource source;

    @Enumerated(EnumType.STRING)
    private JobStatus status;

    @Column(name = "posted_at")
    private LocalDateTime postedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (postedAt == null) {
            postedAt = now;
        }
        if (source == null) {
            source = JobSource.EMPLOYER;
        }
        if (status == null) {
            status = JobStatus.OPEN;
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
