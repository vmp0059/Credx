package com.credx.jobmatching.job.controller;

import com.credx.jobmatching.common.response.ApiResponse;
import com.credx.jobmatching.integration.greenhouse.GreenhouseJobSyncService;
import com.credx.jobmatching.integration.greenhouse.dto.GreenhouseJobsResponse;
import com.credx.jobmatching.integration.greenhouse.dto.GreenhouseSyncResponse;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
@Validated
public class JobController {

    private final GreenhouseJobSyncService greenhouseJobSyncService;

    @GetMapping("/greenhouse/live")
    @PreAuthorize("hasAnyRole('STUDENT', 'EMPLOYER')")
    public ResponseEntity<ApiResponse<GreenhouseJobsResponse>> fetchLiveGreenhouseJobs(
            @RequestParam @NotBlank(message = "Board token is required") String boardToken
    ) {
        GreenhouseJobsResponse response = greenhouseJobSyncService.fetchLiveJobs(boardToken);
        return ResponseEntity.ok(success("Live Greenhouse jobs fetched successfully", response));
    }

    @PostMapping("/greenhouse/sync")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<GreenhouseSyncResponse>> syncGreenhouseBoard(
            @RequestParam @NotBlank(message = "Board token is required") String boardToken
    ) {
        GreenhouseSyncResponse response = greenhouseJobSyncService.syncBoard(boardToken);
        return ResponseEntity.ok(success("Greenhouse jobs synced successfully", response));
    }

    @PostMapping("/greenhouse/sync/configured")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<List<GreenhouseSyncResponse>>> syncConfiguredGreenhouseBoards() {
        List<GreenhouseSyncResponse> response = greenhouseJobSyncService.syncConfiguredBoards();
        return ResponseEntity.ok(success("Configured Greenhouse boards synced successfully", response));
    }

    private <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }
}
