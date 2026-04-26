package com.guiamoney.api.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryResponse(
        String month,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance,
        List<DashboardCategoryExpenseResponse> expensesByCategory,
        List<DashboardRecentTransactionResponse> recentTransactions
) {
}
