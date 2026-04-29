package com.guiamoney.api.category.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

public record CategoryTotalResponse(
    UUID categoryId,
    String categoryName,
    String categoryColor,
    String categoryIcon,
    com.guiamoney.api.category.domain.CategoryType categoryType,
    YearMonth month,
    BigDecimal totalAmount,
    Long transactionCount,
    BigDecimal averageAmount,
    BigDecimal minAmount,
    BigDecimal maxAmount
) {
}
