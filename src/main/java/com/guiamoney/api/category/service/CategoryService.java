package com.guiamoney.api.category.service;

import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import com.guiamoney.api.category.domain.Category;
import com.guiamoney.api.category.dto.CategoryRequest;
import com.guiamoney.api.category.dto.CategoryResponse;
import com.guiamoney.api.category.dto.CategorySummaryResponse;
import com.guiamoney.api.category.dto.CategoryTotalResponse;
import com.guiamoney.api.category.mapper.CategoryMapper;
import com.guiamoney.api.category.repository.CategoryRepository;
import com.guiamoney.api.category.repository.CategoryTotalProjection;
import com.guiamoney.api.shared.exception.ConflictException;
import com.guiamoney.api.shared.exception.ResourceNotFoundException;
import com.guiamoney.api.user.domain.User;
import com.guiamoney.api.user.service.UserService;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final UserService userService;

    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper, UserService userService) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public Page<CategoryResponse> list(Jwt jwt, Pageable pageable) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        return categoryRepository.findByUserId(currentUser.getId(), pageable)
                .map(categoryMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Jwt jwt, UUID categoryId) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        Category category = categoryRepository.findByIdAndUserId(categoryId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return categoryMapper.toResponse(category);
    }

    @Transactional
    public CategoryResponse create(Jwt jwt, CategoryRequest request) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        Category category = new Category();
        category.setUser(currentUser);
        applyChanges(category, request);
        try {
            return categoryMapper.toResponse(categoryRepository.save(category));
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("A category with this name and type already exists for the user");
        }
    }

    @Transactional
    public CategoryResponse update(Jwt jwt, UUID categoryId, CategoryRequest request) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        Category category = categoryRepository.findByIdAndUserId(categoryId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        applyChanges(category, request);
        try {
            return categoryMapper.toResponse(categoryRepository.save(category));
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("A category with this name and type already exists for the user");
        }
    }

    @Transactional
    public void delete(Jwt jwt, UUID categoryId) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        Category category = categoryRepository.findByIdAndUserId(categoryId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        try {
            categoryRepository.delete(category);
            categoryRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Category cannot be deleted because it is linked to transactions");
        }
    }

    private void applyChanges(Category category, CategoryRequest request) {
        category.setName(request.name().trim());
        category.setType(request.type());
        category.setColor(trimToNull(request.color()));
        category.setIcon(trimToNull(request.icon()));
        category.setActive(request.active());
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    @Transactional(readOnly = true)
    public CategorySummaryResponse getTotals(Jwt jwt, String monthParam, com.guiamoney.api.category.domain.CategoryType type) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        YearMonth month = StringUtils.hasText(monthParam) ? YearMonth.parse(monthParam) : YearMonth.now();
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();

        List<CategoryTotalProjection> projections = categoryRepository.findCategoryTotals(
                currentUser.getId(), type, startDate, endDate);

        List<CategoryTotalResponse> categoryTotals = projections.stream()
                .map(this::mapToCategoryTotalResponse)
                .toList();

        BigDecimal totalAmount = categoryTotals.stream()
                .map(CategoryTotalResponse::totalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Long transactionCount = categoryTotals.stream()
                .mapToLong(CategoryTotalResponse::transactionCount)
                .sum();

        return new CategorySummaryResponse(
                month,
                type != null ? type : com.guiamoney.api.category.domain.CategoryType.EXPENSE,
                totalAmount,
                transactionCount,
                categoryTotals
        );
    }

    @Transactional(readOnly = true)
    public List<CategoryTotalResponse> getCategoryTotals(Jwt jwt, UUID categoryId, String monthParam) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        
        // Validar se categoria pertence ao usuário
        Category category = categoryRepository.findByIdAndUserId(categoryId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        YearMonth month = StringUtils.hasText(monthParam) ? YearMonth.parse(monthParam) : YearMonth.now();
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();

        List<CategoryTotalProjection> projections = categoryRepository.findCategoryTotalsByCategoryId(
                currentUser.getId(), categoryId, startDate, endDate);

        return projections.stream()
                .map(this::mapToCategoryTotalResponse)
                .toList();
    }

    private CategoryTotalResponse mapToCategoryTotalResponse(CategoryTotalProjection projection) {
        return new CategoryTotalResponse(
                projection.getCategoryId(),
                projection.getCategoryName(),
                projection.getCategoryColor(),
                projection.getCategoryIcon(),
                com.guiamoney.api.category.domain.CategoryType.valueOf(projection.getCategoryType()),
                projection.getCompetencyMonth(),
                projection.getTotalAmount(),
                projection.getTransactionCount(),
                projection.getAverageAmount(),
                projection.getMinAmount(),
                projection.getMaxAmount()
        );
    }
}
