package com.credx.jobmatching.parser.jobdescription.controller;

import com.credx.jobmatching.common.response.ApiResponse;
import com.credx.jobmatching.parser.jobdescription.dto.JobDescriptionParseRequest;
import com.credx.jobmatching.parser.jobdescription.dto.JobDescriptionParseResponse;
import com.credx.jobmatching.parser.jobdescription.service.JobDescriptionParserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/parser/job-description")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasAnyRole('STUDENT','EMPLOYER','ADMIN')")
public class JobDescriptionParserController {

    private final JobDescriptionParserService parserService;

    @PostMapping("/parse")
    public ResponseEntity<ApiResponse<JobDescriptionParseResponse>> parse(
            @Valid @RequestBody JobDescriptionParseRequest request
    ) {
        JobDescriptionParseResponse response = parserService.parse(request.rawText());
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.<JobDescriptionParseResponse>builder()
                        .success(true)
                        .message("Job description parsed successfully")
                        .data(response)
                        .build());
    }
}

