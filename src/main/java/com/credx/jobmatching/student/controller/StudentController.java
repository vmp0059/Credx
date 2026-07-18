package com.credx.jobmatching.student.controller;

import com.credx.jobmatching.common.response.ApiResponse;
import com.credx.jobmatching.resume.dto.ResumeResponse;
import com.credx.jobmatching.resume.dto.ResumeSkillsResponse;
import com.credx.jobmatching.resume.service.ResumeSkillService;
import com.credx.jobmatching.skill.dto.SkillRequest;
import com.credx.jobmatching.skill.dto.SkillResponse;
import com.credx.jobmatching.student.dto.CgpaUpdateRequest;
import com.credx.jobmatching.student.dto.EducationUpdateRequest;
import com.credx.jobmatching.student.dto.ExperienceUpdateRequest;
import com.credx.jobmatching.student.dto.PreferredLocationUpdateRequest;
import com.credx.jobmatching.student.dto.SocialLinksUpdateRequest;
import com.credx.jobmatching.student.dto.StudentProfileRequest;
import com.credx.jobmatching.student.dto.StudentResponse;
import com.credx.jobmatching.student.service.StudentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {

    private final StudentService studentService;
    private final ResumeSkillService resumeSkillService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<StudentResponse>> getProfile(Authentication authentication) {
        StudentResponse response = studentService.getProfile(authentication.getName());
        return ResponseEntity.ok(success("Student profile fetched successfully", response));
    }

    @PostMapping(value = "/me/resume/skills", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ResumeSkillsResponse>> extractResumeSkills(
            @RequestPart("file") MultipartFile file
    ) {
        ResumeSkillsResponse response = resumeSkillService.extractSkills(file);
        return ResponseEntity.ok(success("Résumé skills extracted successfully", response));
    }

    @PutMapping("/me/profile")
    public ResponseEntity<ApiResponse<StudentResponse>> completeOrUpdateProfile(
            Authentication authentication,
            @Valid @RequestBody StudentProfileRequest request
    ) {
        StudentResponse response = studentService.completeOrUpdateProfile(authentication.getName(), request);
        return ResponseEntity.ok(success("Student profile saved successfully", response));
    }

    @PatchMapping("/me/experience")
    public ResponseEntity<ApiResponse<StudentResponse>> updateExperience(
            Authentication authentication,
            @Valid @RequestBody ExperienceUpdateRequest request
    ) {
        StudentResponse response = studentService.updateExperience(authentication.getName(), request);
        return ResponseEntity.ok(success("Experience updated successfully", response));
    }

    @PatchMapping("/me/education")
    public ResponseEntity<ApiResponse<StudentResponse>> updateEducation(
            Authentication authentication,
            @Valid @RequestBody EducationUpdateRequest request
    ) {
        StudentResponse response = studentService.updateEducation(authentication.getName(), request);
        return ResponseEntity.ok(success("Education updated successfully", response));
    }

    @PatchMapping("/me/cgpa")
    public ResponseEntity<ApiResponse<StudentResponse>> updateCgpa(
            Authentication authentication,
            @Valid @RequestBody CgpaUpdateRequest request
    ) {
        StudentResponse response = studentService.updateCgpa(authentication.getName(), request);
        return ResponseEntity.ok(success("CGPA updated successfully", response));
    }

    @PatchMapping("/me/preferred-location")
    public ResponseEntity<ApiResponse<StudentResponse>> updatePreferredLocation(
            Authentication authentication,
            @Valid @RequestBody PreferredLocationUpdateRequest request
    ) {
        StudentResponse response = studentService.updatePreferredLocation(authentication.getName(), request);
        return ResponseEntity.ok(success("Preferred location updated successfully", response));
    }

    @PatchMapping("/me/social-links")
    public ResponseEntity<ApiResponse<StudentResponse>> updateSocialLinks(
            Authentication authentication,
            @Valid @RequestBody SocialLinksUpdateRequest request
    ) {
        StudentResponse response = studentService.updateSocialLinks(authentication.getName(), request);
        return ResponseEntity.ok(success("Social links updated successfully", response));
    }

    @GetMapping("/me/skills")
    public ResponseEntity<ApiResponse<List<SkillResponse>>> getSkills(Authentication authentication) {
        List<SkillResponse> response = studentService.getSkills(authentication.getName());
        return ResponseEntity.ok(success("Skills fetched successfully", response));
    }

    @PutMapping("/me/skills")
    public ResponseEntity<ApiResponse<List<SkillResponse>>> replaceSkills(
            Authentication authentication,
            @NotNull(message = "Skills request is required")
            @Valid @Size(max = 50, message = "A student can add up to 50 skills")
            @RequestBody List<@NotNull(message = "Skill entry cannot be null") @Valid SkillRequest> request
    ) {
        List<SkillResponse> response = studentService.replaceSkills(authentication.getName(), request);
        return ResponseEntity.ok(success("Skills updated successfully", response));
    }

    @PostMapping("/me/skills")
    public ResponseEntity<ApiResponse<SkillResponse>> addOrUpdateSkill(
            Authentication authentication,
            @Valid @RequestBody SkillRequest request
    ) {
        SkillResponse response = studentService.addOrUpdateSkill(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(success("Skill saved successfully", response));
    }

    @DeleteMapping("/me/skills/{skillId}")
    public ResponseEntity<ApiResponse<Void>> deleteSkill(
            Authentication authentication,
            @PathVariable UUID skillId
    ) {
        studentService.deleteSkill(authentication.getName(), skillId);
        return ResponseEntity.ok(success("Skill deleted successfully", null));
    }

    @PostMapping(value = "/me/resumes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ResumeResponse>> uploadResume(
            Authentication authentication,
            @RequestPart("file") MultipartFile file
    ) {
        ResumeResponse response = studentService.uploadResume(authentication.getName(), file);
        return ResponseEntity.status(HttpStatus.CREATED).body(success("Resume uploaded successfully", response));
    }

    @GetMapping("/me/resumes")
    public ResponseEntity<ApiResponse<List<ResumeResponse>>> getResumes(Authentication authentication) {
        List<ResumeResponse> response = studentService.getResumes(authentication.getName());
        return ResponseEntity.ok(success("Resumes fetched successfully", response));
    }

    private <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }
}
