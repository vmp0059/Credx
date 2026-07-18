package com.credx.jobmatching.integration.greenhouse;

import com.credx.jobmatching.common.exception.ExternalApiException;
import com.credx.jobmatching.integration.greenhouse.dto.GreenhouseBoardResponse;
import com.credx.jobmatching.integration.greenhouse.dto.GreenhouseJobDto;
import com.credx.jobmatching.integration.greenhouse.dto.GreenhouseJobsResponse;
import com.credx.jobmatching.integration.greenhouse.dto.GreenhouseSyncResponse;
import com.credx.jobmatching.job.entity.Job;
import com.credx.jobmatching.job.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class GreenhouseJobSyncService {

    private final GreenhouseClient greenhouseClient;
    private final GreenhouseJobMapper greenhouseJobMapper;
    private final JobRepository jobRepository;

    @Value("${external.greenhouse.board-tokens:}")
    private String configuredBoardTokens;

    @Transactional(readOnly = true)
    public GreenhouseJobsResponse fetchLiveJobs(String boardToken) {
        String normalizedBoardToken = normalizeBoardToken(boardToken);
        GreenhouseJobsResponse response = greenhouseClient.fetchJobs(normalizedBoardToken);
        if (response == null) {
            throw new ExternalApiException("Greenhouse returned an empty jobs response");
        }
        return response;
    }

    @Transactional
    public GreenhouseSyncResponse syncBoard(String boardToken) {
        String normalizedBoardToken = normalizeBoardToken(boardToken);
        GreenhouseBoardResponse board = greenhouseClient.fetchBoard(normalizedBoardToken);
        GreenhouseJobsResponse response = fetchLiveJobs(normalizedBoardToken);

        List<GreenhouseJobDto> liveJobs = response.jobs() == null ? List.of() : response.jobs();
        String companyName = resolveCompanyName(board, normalizedBoardToken);

        int created = 0;
        int updated = 0;
        int skipped = 0;

        for (GreenhouseJobDto greenhouseJob : liveJobs) {
            if (greenhouseJob == null || greenhouseJob.id() == null || !StringUtils.hasText(greenhouseJob.title())) {
                skipped++;
                continue;
            }

            String externalId = greenhouseJobMapper.externalId(normalizedBoardToken, greenhouseJob);
            Job job = jobRepository.findByGreenhouseJobId(externalId).orElse(null);

            if (job == null) {
                jobRepository.save(greenhouseJobMapper.toNewJob(greenhouseJob, normalizedBoardToken, companyName));
                created++;
            } else {
                greenhouseJobMapper.updateJob(job, greenhouseJob, companyName);
                updated++;
            }
        }

        return new GreenhouseSyncResponse(
                normalizedBoardToken,
                liveJobs.size(),
                created,
                updated,
                skipped,
                LocalDateTime.now()
        );
    }

    @Transactional
    public List<GreenhouseSyncResponse> syncConfiguredBoards() {
        return configuredBoardTokens()
                .stream()
                .map(this::syncBoard)
                .toList();
    }

    public List<String> configuredBoardTokens() {
        if (!StringUtils.hasText(configuredBoardTokens)) {
            return List.of();
        }

        return Arrays.stream(configuredBoardTokens.split(","))
                .filter(StringUtils::hasText)
                .map(this::normalizeBoardToken)
                .distinct()
                .toList();
    }

    private String resolveCompanyName(GreenhouseBoardResponse board, String boardToken) {
        if (board != null && StringUtils.hasText(board.name())) {
            return board.name().trim();
        }
        return boardToken;
    }

    private String normalizeBoardToken(String boardToken) {
        if (!StringUtils.hasText(boardToken)) {
            throw new ExternalApiException("Greenhouse board token is required");
        }
        return boardToken.trim().toLowerCase(Locale.ROOT);
    }
}
