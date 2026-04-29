package com.guiamoney.api.category.repository;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

public interface CategoryTotalProjection {
    UUID getCategoryId();
    String getCategoryName();
    String getCategoryColor();
    String getCategoryIcon();
    String getCategoryType();
    YearMonth getCompetencyMonth();
    BigDecimal getTotalAmount();
    Long getTransactionCount();
    BigDecimal getAverageAmount();
    BigDecimal getMinAmount();
    BigDecimal getMaxAmount();
}
