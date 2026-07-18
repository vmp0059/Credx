package com.credx.jobmatching.integration.greenhouse.dto;

import java.util.List;

public record GreenhouseJobsResponse(
        List<GreenhouseJobDto> jobs,
        GreenhouseMetaDto meta
) {
}
