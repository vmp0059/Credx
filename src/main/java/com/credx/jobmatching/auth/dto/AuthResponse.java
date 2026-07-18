package com.credx.jobmatching.auth.dto;

import com.credx.jobmatching.common.enums.UserRole;

import java.util.UUID;

public record AuthResponse(
        UUID userId,
        String email,
        UserRole role,
        String accessToken,
        String tokenType,
        long expiresInMs
) {
}
