package com.guiamoney.api.account.service;

import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.guiamoney.api.account.domain.Account;
import com.guiamoney.api.account.dto.AccountRequest;
import com.guiamoney.api.account.dto.AccountResponse;
import com.guiamoney.api.account.repository.AccountRepository;
import com.guiamoney.api.shared.exception.ConflictException;
import com.guiamoney.api.shared.exception.ResourceNotFoundException;
import com.guiamoney.api.user.domain.User;
import com.guiamoney.api.user.service.UserService;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserService userService;

    public AccountService(AccountRepository accountRepository, UserService userService) {
        this.accountRepository = accountRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public Page<AccountResponse> list(Jwt jwt, Pageable pageable) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        return accountRepository.findByUserId(currentUser.getId(), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public AccountResponse getById(Jwt jwt, UUID accountId) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        Account account = accountRepository.findByIdAndUserId(accountId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        return toResponse(account);
    }

    @Transactional
    public AccountResponse create(Jwt jwt, AccountRequest request) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);

        Account account = new Account();
        account.setUser(currentUser);
        applyChanges(account, request);

        try {
            return toResponse(accountRepository.save(account));
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("An account with this name already exists for the user");
        }
    }

    @Transactional
    public AccountResponse update(Jwt jwt, UUID accountId, AccountRequest request) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);

        Account account = accountRepository.findByIdAndUserId(accountId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        applyChanges(account, request);

        try {
            return toResponse(accountRepository.save(account));
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("An account with this name already exists for the user");
        }
    }

    @Transactional
    public void delete(Jwt jwt, UUID accountId) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        Account account = accountRepository.findByIdAndUserId(accountId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        try {
            accountRepository.delete(account);
            accountRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Account cannot be deleted because it is linked to transactions");
        }
    }

    private void applyChanges(Account account, AccountRequest request) {
        account.setName(request.name().trim());
        account.setType(request.type());
        account.setInstitution(trimToNull(request.institution()));
        account.setColor(trimToNull(request.color()));
        account.setActive(request.active());
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getUser().getId(),
                account.getName(),
                account.getType(),
                account.getInstitution(),
                account.getColor(),
                account.isActive(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}
