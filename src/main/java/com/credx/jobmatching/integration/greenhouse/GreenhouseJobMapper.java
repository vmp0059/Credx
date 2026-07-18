package com.credx.jobmatching.integration.greenhouse;

import com.credx.jobmatching.common.enums.JobSource;
import com.credx.jobmatching.common.enums.JobStatus;
import com.credx.jobmatching.integration.greenhouse.dto.GreenhouseJobDto;
import com.credx.jobmatching.job.entity.Job;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class GreenhouseJobMapper {

    public Job toNewJob(GreenhouseJobDto source, String boardToken, String companyName) {
        Job job = new Job();
        job.setGreenhouseJobId(externalId(boardToken, source));
        job.setSource(JobSource.GREENHOUSE);
        job.setStatus(JobStatus.OPEN);
        apply(job, source, companyName);
        return job;
    }

    public void updateJob(Job target, GreenhouseJobDto source, String companyName) {
        apply(target, source, companyName);
        target.setSource(JobSource.GREENHOUSE);
        if (target.getStatus() == null) {
            target.setStatus(JobStatus.OPEN);
        }
    }

    public String externalId(String boardToken, GreenhouseJobDto source) {
        return boardToken + ":" + source.id();
    }

    private void apply(Job target, GreenhouseJobDto source, String companyName) {
        target.setTitle(source.title());
        target.setCompanyName(companyName);
        target.setLocation(source.location() == null ? null : source.location().name());
        target.setDescription(source.content() == null || source.content().isBlank()
                ? "No description provided by Greenhouse."
                : source.content());
        target.setApplyUrl(source.absoluteUrl());
        target.setPostedAt(toLocalDateTime(source));
    }

    private LocalDateTime toLocalDateTime(GreenhouseJobDto source) {
        if (source.updatedAt() == null) {
            return LocalDateTime.now();
        }
        return source.updatedAt().toLocalDateTime();
    }
}
