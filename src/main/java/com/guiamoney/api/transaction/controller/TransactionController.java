package com.guiamoney.api.transaction.controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.guiamoney.api.transaction.dto.TransactionFilter;
import com.guiamoney.api.transaction.dto.TransactionRequest;
import com.guiamoney.api.transaction.dto.TransactionResponse;
import com.guiamoney.api.transaction.service.TransactionService;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public Page<TransactionResponse> list(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") String month,
            @RequestParam(required = false) UUID accountId,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) com.guiamoney.api.transaction.domain.TransactionType type,
            @RequestParam(required = false) Boolean ignored,
            @PageableDefault(size = 20, sort = "transactionDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        TransactionFilter filter = new TransactionFilter(search, 
            month != null ? java.time.YearMonth.parse(month) : null, 
            accountId, categoryId, type, ignored);
        
        return transactionService.list(jwt, filter, pageable);
    }

    @GetMapping("/{transactionId}")
    public TransactionResponse getById(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID transactionId) {
        return transactionService.getById(jwt, transactionId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TransactionRequest request
    ) {
        return transactionService.create(jwt, request);
    }

    @PutMapping("/{transactionId}")
    public TransactionResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID transactionId,
            @Valid @RequestBody TransactionRequest request
    ) {
        return transactionService.update(jwt, transactionId, request);
    }

    @DeleteMapping("/{transactionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID transactionId) {
        transactionService.delete(jwt, transactionId);
    }
}
