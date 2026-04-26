package com.guiamoney.api.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.guiamoney.api.transaction.domain.TransactionType;

public record DashboardRecentTransactionResponse(
        UUID transactionId,
        LocalDate transactionDate,
        String description,
        BigDecimal amount,
        TransactionType type,
        String accountName,
        String categoryName,
        boolean ignored
) {
}
