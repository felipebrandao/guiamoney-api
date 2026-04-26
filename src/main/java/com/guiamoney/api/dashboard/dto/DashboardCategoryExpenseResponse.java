package com.guiamoney.api.dashboard.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DashboardCategoryExpenseResponse(
        UUID categoryId,
        String categoryName,
        BigDecimal totalAmount
) {
}
