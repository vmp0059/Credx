package com.credx.jobmatching.student.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record EducationUpdateRequest(
        @Size(max = 150, message = "Degree cannot exceed 150 characters")
        String degree,

        @Size(max = 150, message = "University cannot exceed 150 characters")
        String university,

        @Min(value = 1950, message = "Graduation year must be valid")
        @Max(value = 2100, message = "Graduation year must be valid")
        Integer graduationYear
) {
}
