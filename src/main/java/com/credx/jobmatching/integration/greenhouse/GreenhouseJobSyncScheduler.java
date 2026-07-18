package com.credx.jobmatching.integration.greenhouse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "external.greenhouse.sync", name = "enabled", havingValue = "true")
public class GreenhouseJobSyncScheduler {

    private final GreenhouseJobSyncService greenhouseJobSyncService;

    @Scheduled(cron = "${external.greenhouse.sync.cron}")
    public void syncConfiguredBoards() {
        log.info("Starting scheduled Greenhouse job sync");
        greenhouseJobSyncService.syncConfiguredBoards()
                .forEach(result -> log.info(
                        "Greenhouse sync completed for boardToken={}, fetched={}, created={}, updated={}, skipped={}",
                        result.boardToken(),
                        result.fetched(),
                        result.created(),
                        result.updated(),
                        result.skipped()
                ));
    }
}
