package com.guiamoney.api.transaction.repository;

import java.math.BigDecimal;
import java.util.UUID;

public interface CategoryExpenseProjection {

    UUID getCategoryId();

    String getCategoryName();

    BigDecimal getTotalAmount();
}
