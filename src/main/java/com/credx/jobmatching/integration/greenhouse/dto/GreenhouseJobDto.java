package com.credx.jobmatching.integration.greenhouse.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
import java.util.List;

public record GreenhouseJobDto(
        Long id,
        @JsonProperty("internal_job_id")
        Long internalJobId,
        String title,
        @JsonProperty("updated_at")
        OffsetDateTime updatedAt,
        @JsonProperty("requisition_id")
        String requisitionId,
        GreenhouseLocationDto location,
        @JsonProperty("absolute_url")
        String absoluteUrl,
        String language,
        Object metadata,
        String content,
        List<GreenhouseDepartmentDto> departments,
        List<GreenhouseOfficeDto> offices
) {
}
