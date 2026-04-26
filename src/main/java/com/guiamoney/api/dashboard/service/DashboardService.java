package com.guiamoney.api.dashboard.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.guiamoney.api.dashboard.dto.DashboardCategoryExpenseResponse;
import com.guiamoney.api.dashboard.dto.DashboardRecentTransactionResponse;
import com.guiamoney.api.dashboard.dto.DashboardSummaryResponse;
import com.guiamoney.api.transaction.domain.TransactionType;
import com.guiamoney.api.transaction.repository.TransactionRepository;
import com.guiamoney.api.user.domain.User;
import com.guiamoney.api.user.service.UserService;

@Service
public class DashboardService {

    private final TransactionRepository transactionRepository;
    private final UserService userService;

    public DashboardService(TransactionRepository transactionRepository, UserService userService) {
        this.transactionRepository = transactionRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary(Jwt jwt, String monthParam) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        YearMonth month = StringUtils.hasText(monthParam) ? YearMonth.parse(monthParam) : YearMonth.now();
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();

        BigDecimal totalIncome = transactionRepository.sumAmountByTypeAndPeriod(
                currentUser.getId(),
                TransactionType.INCOME,
                startDate,
                endDate
        );

        BigDecimal totalExpense = transactionRepository.sumAmountByTypeAndPeriod(
                currentUser.getId(),
                TransactionType.EXPENSE,
                startDate,
                endDate
        );

        BigDecimal balance = totalIncome.subtract(totalExpense);

        List<DashboardCategoryExpenseResponse> expensesByCategory = transactionRepository
                .summarizeExpensesByCategory(currentUser.getId(), startDate, endDate)
                .stream()
                .map(row -> new DashboardCategoryExpenseResponse(
                        row.getCategoryId(),
                        row.getCategoryName(),
                        row.getTotalAmount()
                ))
                .toList();

        List<DashboardRecentTransactionResponse> recentTransactions = transactionRepository
                .findByUserIdOrderByTransactionDateDescCreatedAtDesc(currentUser.getId(), PageRequest.of(0, 10))
                .stream()
                .map(transaction -> new DashboardRecentTransactionResponse(
                        transaction.getId(),
                        transaction.getTransactionDate(),
                        transaction.getDescription(),
                        transaction.getAmount(),
                        transaction.getType(),
                        transaction.getAccount().getName(),
                        transaction.getCategory() != null ? transaction.getCategory().getName() : null,
                        transaction.isIgnored()
                ))
                .toList();

        return new DashboardSummaryResponse(
                month.toString(),
                totalIncome,
                totalExpense,
                balance,
                expensesByCategory,
                recentTransactions
        );
    }
}
