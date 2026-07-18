package com.credx.jobmatching.integration.greenhouse;

import com.credx.jobmatching.common.exception.ExternalApiException;
import com.credx.jobmatching.integration.greenhouse.dto.GreenhouseBoardResponse;
import com.credx.jobmatching.integration.greenhouse.dto.GreenhouseJobsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class GreenhouseClient {

    private final RestClient greenhouseRestClient;

    public GreenhouseBoardResponse fetchBoard(String boardToken) {
        try {
            return greenhouseRestClient.get()
                    .uri("/v1/boards/{boardToken}", boardToken)
                    .retrieve()
                    .body(GreenhouseBoardResponse.class);
        } catch (RestClientException ex) {
            throw new ExternalApiException("Failed to fetch Greenhouse board", ex);
        }
    }

    public GreenhouseJobsResponse fetchJobs(String boardToken) {
        try {
            return greenhouseRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/boards/{boardToken}/jobs")
                            .queryParam("content", "true")
                            .build(boardToken))
                    .retrieve()
                    .body(GreenhouseJobsResponse.class);
        } catch (RestClientException ex) {
            throw new ExternalApiException("Failed to fetch Greenhouse jobs", ex);
        }
    }
}
