package com.guiamoney.api.transaction.specification;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import com.guiamoney.api.transaction.domain.Transaction;
import com.guiamoney.api.transaction.dto.TransactionFilter;

public class TransactionSpecification {

    public static Specification<Transaction> withFilters(UUID userId, TransactionFilter filter) {
        return Specification.where(byUserId(userId))
                .and(bySearch(filter.search()))
                .and(byMonth(filter.month()))
                .and(byAccount(filter.accountId()))
                .and(byCategory(filter.categoryId()))
                .and(byType(filter.type()))
                .and(byIgnored(filter.ignored()));
    }

    private static Specification<Transaction> byUserId(UUID userId) {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.equal(root.get("user").get("id"), userId);
    }

    private static Specification<Transaction> bySearch(String search) {
        if (!StringUtils.hasText(search)) {
            return Specification.where(null);
        }
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.like(
                criteriaBuilder.lower(root.get("description")),
                "%" + search.toLowerCase() + "%"
            );
    }

    private static Specification<Transaction> byMonth(java.time.YearMonth month) {
        if (month == null) {
            return Specification.where(null);
        }
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.between(root.get("competencyMonth"), startDate, endDate);
    }

    private static Specification<Transaction> byAccount(UUID accountId) {
        if (accountId == null) {
            return Specification.where(null);
        }
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.equal(root.get("account").get("id"), accountId);
    }

    private static Specification<Transaction> byCategory(UUID categoryId) {
        if (categoryId == null) {
            return Specification.where(null);
        }
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.equal(root.get("category").get("id"), categoryId);
    }

    private static Specification<Transaction> byType(com.guiamoney.api.transaction.domain.TransactionType type) {
        if (type == null) {
            return Specification.where(null);
        }
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.equal(root.get("type"), type);
    }

    private static Specification<Transaction> byIgnored(Boolean ignored) {
        if (ignored == null) {
            return Specification.where(null);
        }
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.equal(root.get("ignored"), ignored);
    }
}
