package com.guiamoney.api.category.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.guiamoney.api.category.domain.CategoryType;

public record CategoryResponse(
        UUID id,
        UUID userId,
        String name,
        CategoryType type,
        String color,
        String icon,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
