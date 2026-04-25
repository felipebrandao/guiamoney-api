package com.guiamoney.api.user.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserMeResponse(
        UUID id,
        String externalAuthUserId,
        String email,
        String fullName,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}

