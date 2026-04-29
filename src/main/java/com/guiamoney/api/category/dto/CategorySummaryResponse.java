package com.guiamoney.api.category.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record CategorySummaryResponse(
    YearMonth month,
    com.guiamoney.api.category.domain.CategoryType categoryType,
    BigDecimal totalAmount,
    Long transactionCount,
    List<CategoryTotalResponse> categories
) {
}
