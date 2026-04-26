package com.guiamoney.api.account.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.guiamoney.api.account.domain.AccountType;

public record AccountResponse(
        UUID id,
        UUID userId,
        String name,
        AccountType type,
        String institution,
        String color,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
