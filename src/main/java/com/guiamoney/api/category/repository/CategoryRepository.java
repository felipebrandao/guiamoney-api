package com.guiamoney.api.category.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.guiamoney.api.category.domain.Category;
import com.guiamoney.api.category.domain.CategoryType;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    Page<Category> findByUserId(UUID userId, Pageable pageable);

    Optional<Category> findByIdAndUserId(UUID id, UUID userId);

    @Query("""
            select 
                c.id as categoryId,
                c.name as categoryName,
                c.color as categoryColor,
                c.icon as categoryIcon,
                c.type as categoryType,
                function('yearmonth', t.competencyMonth) as competencyMonth,
                coalesce(sum(t.amount), 0) as totalAmount,
                coalesce(count(t.id), 0) as transactionCount,
                coalesce(avg(t.amount), 0) as averageAmount,
                coalesce(min(t.amount), 0) as minAmount,
                coalesce(max(t.amount), 0) as maxAmount
            from Category c
            left join Transaction t on c.id = t.category.id 
                and t.user.id = :userId 
                and t.ignored = false
                and (:startDate is null or t.competencyMonth >= :startDate)
                and (:endDate is null or t.competencyMonth <= :endDate)
            where c.user.id = :userId
                and (:type is null or c.type = :type)
            group by c.id, c.name, c.color, c.icon, c.type, function('yearmonth', t.competencyMonth)
            having coalesce(sum(t.amount), 0) > 0
            order by totalAmount desc
            """)
    List<CategoryTotalProjection> findCategoryTotals(
            @Param("userId") UUID userId,
            @Param("type") CategoryType type,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
            select 
                c.id as categoryId,
                c.name as categoryName,
                c.color as categoryColor,
                c.icon as categoryIcon,
                c.type as categoryType,
                function('yearmonth', t.competencyMonth) as competencyMonth,
                coalesce(sum(t.amount), 0) as totalAmount,
                coalesce(count(t.id), 0) as transactionCount,
                coalesce(avg(t.amount), 0) as averageAmount,
                coalesce(min(t.amount), 0) as minAmount,
                coalesce(max(t.amount), 0) as maxAmount
            from Category c
            left join Transaction t on c.id = t.category.id 
                and t.user.id = :userId 
                and t.ignored = false
                and (:startDate is null or t.competencyMonth >= :startDate)
                and (:endDate is null or t.competencyMonth <= :endDate)
            where c.user.id = :userId
                and c.id = :categoryId
            group by c.id, c.name, c.color, c.icon, c.type, function('yearmonth', t.competencyMonth)
            order by competencyMonth desc
            """)
    List<CategoryTotalProjection> findCategoryTotalsByCategoryId(
            @Param("userId") UUID userId,
            @Param("categoryId") UUID categoryId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
