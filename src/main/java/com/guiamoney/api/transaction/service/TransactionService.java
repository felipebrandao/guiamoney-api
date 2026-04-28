package com.guiamoney.api.transaction.service;

import java.time.YearMonth;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.guiamoney.api.account.domain.Account;
import com.guiamoney.api.account.repository.AccountRepository;
import com.guiamoney.api.category.domain.Category;
import com.guiamoney.api.category.domain.CategoryType;
import com.guiamoney.api.category.repository.CategoryRepository;
import com.guiamoney.api.shared.exception.BusinessException;
import com.guiamoney.api.shared.exception.ResourceNotFoundException;
import com.guiamoney.api.transaction.domain.Transaction;
import com.guiamoney.api.transaction.domain.TransactionType;
import com.guiamoney.api.transaction.dto.TransactionFilter;
import com.guiamoney.api.transaction.dto.TransactionRequest;
import com.guiamoney.api.transaction.dto.TransactionResponse;
import com.guiamoney.api.transaction.mapper.TransactionMapper;
import com.guiamoney.api.transaction.repository.TransactionRepository;
import com.guiamoney.api.transaction.specification.TransactionSpecification;
import com.guiamoney.api.user.domain.User;
import com.guiamoney.api.user.service.UserService;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionMapper transactionMapper;
    private final UserService userService;

    public TransactionService(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository,
            CategoryRepository categoryRepository,
            TransactionMapper transactionMapper,
            UserService userService
    ) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
        this.transactionMapper = transactionMapper;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> list(Jwt jwt, Pageable pageable) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        return transactionRepository.findByUserId(currentUser.getId(), pageable)
                .map(transactionMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> list(Jwt jwt, TransactionFilter filter, Pageable pageable) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        return transactionRepository.findAll(
                TransactionSpecification.withFilters(currentUser.getId(), filter), pageable)
                .map(transactionMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TransactionResponse getById(Jwt jwt, UUID transactionId) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        return transactionMapper.toResponse(transaction);
    }

    @Transactional
    public TransactionResponse create(Jwt jwt, TransactionRequest request) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        Transaction transaction = new Transaction();
        transaction.setUser(currentUser);
        applyChanges(transaction, currentUser.getId(), request);
        return transactionMapper.toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse update(Jwt jwt, UUID transactionId, TransactionRequest request) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        applyChanges(transaction, currentUser.getId(), request);
        return transactionMapper.toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public void delete(Jwt jwt, UUID transactionId) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        transactionRepository.delete(transaction);
    }

    private void applyChanges(Transaction transaction, UUID userId, TransactionRequest request) {
        Account account = accountRepository.findByIdAndUserId(request.accountId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for this user"));

        Category category = resolveCategory(userId, request);

        transaction.setAccount(account);
        transaction.setCategory(category);
        transaction.setType(request.type());
        transaction.setDescription(request.description().trim());
        transaction.setAmount(request.amount());
        transaction.setTransactionDate(request.transactionDate());
        transaction.setCompetencyMonth(resolveCompetencyMonth(request));
        transaction.setNotes(trimToNull(request.notes()));
        transaction.setIgnored(request.ignored());
    }

    private Category resolveCategory(UUID userId, TransactionRequest request) {
        if (request.type() == TransactionType.TRANSFER) {
            if (request.categoryId() != null) {
                throw new BusinessException("Transfer transaction must not have category");
            }
            return null;
        }

        if (request.categoryId() == null) {
            throw new BusinessException("Category is required for income and expense transactions");
        }

        Category category = categoryRepository.findByIdAndUserId(request.categoryId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found for this user"));

        if (request.type() == TransactionType.INCOME && category.getType() != CategoryType.INCOME) {
            throw new BusinessException("Income transaction must use an INCOME category");
        }

        if (request.type() == TransactionType.EXPENSE && category.getType() != CategoryType.EXPENSE) {
            throw new BusinessException("Expense transaction must use an EXPENSE category");
        }

        return category;
    }

    private java.time.LocalDate resolveCompetencyMonth(TransactionRequest request) {
        if (StringUtils.hasText(request.competencyMonth())) {
            return YearMonth.parse(request.competencyMonth()).atDay(1);
        }
        return YearMonth.from(request.transactionDate()).atDay(1);
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
