package com.guiamoney.api.transaction.dto;

import java.time.YearMonth;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;

import com.guiamoney.api.transaction.domain.TransactionType;

import jakarta.validation.constraints.Pattern;

public record TransactionFilter(
    
    String search,
    
    @DateTimeFormat(pattern = "yyyy-MM")
    YearMonth month,
    
    UUID accountId,
    
    UUID categoryId,
    
    TransactionType type,
    
    Boolean ignored
    
) {
}
