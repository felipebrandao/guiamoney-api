package com.guiamoney.api.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.guiamoney.api.transaction.domain.TransactionType;

public record TransactionResponse(
        UUID id,
        UUID userId,
        UUID accountId,
        UUID categoryId,
        TransactionType type,
        String description,
        BigDecimal amount,
        LocalDate transactionDate,
        String competencyMonth,
        String notes,
        boolean ignored,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
