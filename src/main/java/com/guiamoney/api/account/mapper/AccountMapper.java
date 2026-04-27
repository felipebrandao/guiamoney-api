package com.guiamoney.api.account.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.guiamoney.api.account.domain.Account;
import com.guiamoney.api.account.dto.AccountRequest;
import com.guiamoney.api.account.dto.AccountResponse;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    
    @Mapping(source = "user.id", target = "userId")
    AccountResponse toResponse(Account account);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Account toEntity(AccountRequest request);
}

