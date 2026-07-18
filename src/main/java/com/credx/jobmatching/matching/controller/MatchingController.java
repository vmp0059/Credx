package com.credx.jobmatching.matching.controller;

import com.credx.jobmatching.common.response.ApiResponse;
import com.credx.jobmatching.matching.dto.MatchResponse;
import com.credx.jobmatching.matching.service.MatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/matches")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class MatchingController {

    private final MatchingService matchingService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<MatchResponse>>> getMatches(Authentication authentication) {
        List<MatchResponse> matches = matchingService.getMatchesForStudent(authentication.getName());
        return ResponseEntity.ok(success("Matches computed successfully", matches));
    }

    private <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }
}
