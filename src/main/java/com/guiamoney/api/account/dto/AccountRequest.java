package com.guiamoney.api.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.guiamoney.api.account.domain.AccountType;

public record AccountRequest(
        @NotBlank @Size(max = 120) String name,
        @NotNull AccountType type,
        @Size(max = 120) String institution,
        @Size(max = 20) String color,
        @NotNull Boolean active
) {
}
