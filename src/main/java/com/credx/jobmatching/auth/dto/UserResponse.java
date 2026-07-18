package com.credx.jobmatching.auth.dto;

import com.credx.jobmatching.common.enums.UserRole;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        UserRole role,
        boolean active
) {
}
