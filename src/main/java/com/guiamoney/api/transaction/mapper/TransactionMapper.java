package com.guiamoney.api.transaction.mapper;

import java.time.LocalDate;
import java.time.YearMonth;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import com.guiamoney.api.transaction.domain.Transaction;
import com.guiamoney.api.transaction.dto.TransactionRequest;
import com.guiamoney.api.transaction.dto.TransactionResponse;

@Mapper(componentModel = "spring")
public interface TransactionMapper {
    
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "account.id", target = "accountId")
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "competencyMonth", target = "competencyMonth", qualifiedByName = "localDateToYearMonthString")
    TransactionResponse toResponse(Transaction transaction);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "account", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Transaction toEntity(TransactionRequest request);
    
    @Named("localDateToYearMonthString")
    default String localDateToYearMonthString(LocalDate date) {
        if (date == null) {
            return null;
        }
        return YearMonth.from(date).toString();
    }
}




