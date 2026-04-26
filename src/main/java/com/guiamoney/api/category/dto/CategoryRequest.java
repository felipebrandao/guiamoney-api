package com.guiamoney.api.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.guiamoney.api.category.domain.CategoryType;

public record CategoryRequest(
        @NotBlank @Size(max = 120) String name,
        @NotNull CategoryType type,
        @Size(max = 20) String color,
        @Size(max = 60) String icon,
        @NotNull Boolean active
) {
}
