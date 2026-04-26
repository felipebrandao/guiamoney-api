package com.guiamoney.api.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import com.guiamoney.api.transaction.domain.TransactionType;

public record TransactionRequest(
        @NotNull UUID accountId,
        UUID categoryId,
        @NotNull TransactionType type,
        @NotBlank @Size(max = 255) String description,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotNull LocalDate transactionDate,
        @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "must follow pattern yyyy-MM") String competencyMonth,
        @Size(max = 1000) String notes,
        @NotNull Boolean ignored
) {
}
