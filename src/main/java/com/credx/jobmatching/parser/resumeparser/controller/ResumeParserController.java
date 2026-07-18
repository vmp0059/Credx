package com.credx.jobmatching.parser.resumeparser.controller;

import com.credx.jobmatching.common.response.ApiResponse;
import com.credx.jobmatching.parser.resumeparser.dto.ResumeParseResponse;
import com.credx.jobmatching.parser.resumeparser.service.ResumeParserService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/parser/resume")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasAnyRole('STUDENT','EMPLOYER','ADMIN')")
public class ResumeParserController {

    private final ResumeParserService resumeParserService;

    @PostMapping(value = "/parse", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ResumeParseResponse>> parseResumePdf(
            @RequestPart("file") @NotNull MultipartFile file
    ) {
        ResumeParseResponse response = resumeParserService.parsePdf(file);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.<ResumeParseResponse>builder()
                        .success(true)
                        .message("Resume parsed successfully")
                        .data(response)
                        .build());
    }
}

