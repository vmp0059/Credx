package com.credx.jobmatching.integration.greenhouse.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record GreenhouseOfficeDto(
        Long id,
        String name,
        String location,
        @JsonProperty("parent_id")
        Long parentId,
        @JsonProperty("child_ids")
        List<Long> childIds
) {
}
