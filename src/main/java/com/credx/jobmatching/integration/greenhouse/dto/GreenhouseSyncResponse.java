package com.credx.jobmatching.integration.greenhouse.dto;

import java.time.LocalDateTime;

public record GreenhouseSyncResponse(
        String boardToken,
        int fetched,
        int created,
        int updated,
        int skipped,
        LocalDateTime syncedAt
) {
}
