package com.guiamoney.api.transaction.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.guiamoney.api.transaction.domain.Transaction;
import com.guiamoney.api.transaction.domain.TransactionType;

public interface TransactionRepository extends JpaRepository<Transaction, UUID>, JpaSpecificationExecutor<Transaction> {

    Page<Transaction> findByUserId(UUID userId, Pageable pageable);

    Optional<Transaction> findByIdAndUserId(UUID id, UUID userId);

    Page<Transaction> findByUserIdOrderByTransactionDateDescCreatedAtDesc(UUID userId, Pageable pageable);

    @Query("""
            select coalesce(sum(t.amount), 0)
            from Transaction t
            where t.user.id = :userId
              and t.type = :type
              and t.ignored = false
              and t.transactionDate between :startDate and :endDate
            """)
    BigDecimal sumAmountByTypeAndPeriod(
            @Param("userId") UUID userId,
            @Param("type") TransactionType type,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
            select c.id as categoryId,
                   c.name as categoryName,
                   coalesce(sum(t.amount), 0) as totalAmount
            from Transaction t
            join t.category c
            where t.user.id = :userId
              and t.type = com.guiamoney.api.transaction.domain.TransactionType.EXPENSE
              and t.ignored = false
              and t.transactionDate between :startDate and :endDate
            group by c.id, c.name
            order by totalAmount desc
            """)
    List<CategoryExpenseProjection> summarizeExpensesByCategory(
            @Param("userId") UUID userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
