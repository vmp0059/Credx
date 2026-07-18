package com.credx.jobmatching.employer.controller;

import com.credx.jobmatching.common.response.ApiResponse;
import com.credx.jobmatching.employer.dto.ApplicantResponse;
import com.credx.jobmatching.employer.dto.EmployerProfileRequest;
import com.credx.jobmatching.employer.dto.EmployerResponse;
import com.credx.jobmatching.employer.service.EmployerService;
import com.credx.jobmatching.job.dto.JobRequest;
import com.credx.jobmatching.job.dto.JobResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/employers")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('EMPLOYER')")
public class EmployerController {

    private final EmployerService employerService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<EmployerResponse>> getCompany(Authentication authentication) {
        EmployerResponse response = employerService.getCompany(authentication.getName());
        return ResponseEntity.ok(success("Company profile fetched successfully", response));
    }

    @PutMapping("/me/company")
    public ResponseEntity<ApiResponse<EmployerResponse>> createOrUpdateCompany(
            Authentication authentication,
            @Valid @RequestBody EmployerProfileRequest request
    ) {
        EmployerResponse response = employerService.createOrUpdateCompany(authentication.getName(), request);
        return ResponseEntity.ok(success("Company profile saved successfully", response));
    }

    @PostMapping("/me/jobs")
    public ResponseEntity<ApiResponse<JobResponse>> createJob(
            Authentication authentication,
            @Valid @RequestBody JobRequest request
    ) {
        JobResponse response = employerService.createJob(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(success("Job created successfully", response));
    }

    @PutMapping("/me/jobs/{jobId}")
    public ResponseEntity<ApiResponse<JobResponse>> updateJob(
            Authentication authentication,
            @PathVariable UUID jobId,
            @Valid @RequestBody JobRequest request
    ) {
        JobResponse response = employerService.updateJob(authentication.getName(), jobId, request);
        return ResponseEntity.ok(success("Job updated successfully", response));
    }

    @DeleteMapping("/me/jobs/{jobId}")
    public ResponseEntity<ApiResponse<Void>> deleteJob(
            Authentication authentication,
            @PathVariable UUID jobId
    ) {
        employerService.deleteJob(authentication.getName(), jobId);
        return ResponseEntity.ok(success("Job deleted successfully", null));
    }

    @GetMapping("/me/jobs")
    public ResponseEntity<ApiResponse<List<JobResponse>>> getPostedJobs(Authentication authentication) {
        List<JobResponse> response = employerService.getPostedJobs(authentication.getName());
        return ResponseEntity.ok(success("Posted jobs fetched successfully", response));
    }

    @GetMapping("/me/jobs/{jobId}")
    public ResponseEntity<ApiResponse<JobResponse>> getPostedJob(
            Authentication authentication,
            @PathVariable UUID jobId
    ) {
        JobResponse response = employerService.getPostedJob(authentication.getName(), jobId);
        return ResponseEntity.ok(success("Posted job fetched successfully", response));
    }

    @GetMapping("/me/applicants")
    public ResponseEntity<ApiResponse<List<ApplicantResponse>>> getApplicants(Authentication authentication) {
        List<ApplicantResponse> response = employerService.getApplicants(authentication.getName());
        return ResponseEntity.ok(success("Applicants fetched successfully", response));
    }

    @GetMapping("/me/jobs/{jobId}/applicants")
    public ResponseEntity<ApiResponse<List<ApplicantResponse>>> getApplicantsForJob(
            Authentication authentication,
            @PathVariable UUID jobId
    ) {
        List<ApplicantResponse> response = employerService.getApplicantsForJob(authentication.getName(), jobId);
        return ResponseEntity.ok(success("Job applicants fetched successfully", response));
    }

    private <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }
}
