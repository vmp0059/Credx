package com.credx.jobmatching.integration.greenhouse.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record GreenhouseDepartmentDto(
        Long id,
        String name,
        @JsonProperty("parent_id")
        Long parentId,
        @JsonProperty("child_ids")
        List<Long> childIds
) {
}
