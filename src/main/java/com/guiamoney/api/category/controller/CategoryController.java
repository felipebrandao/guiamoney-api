package com.guiamoney.api.category.controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.format.annotation.DateTimeFormat;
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

import com.guiamoney.api.category.dto.CategoryRequest;
import com.guiamoney.api.category.dto.CategoryResponse;
import com.guiamoney.api.category.dto.CategorySummaryResponse;
import com.guiamoney.api.category.dto.CategoryTotalResponse;
import com.guiamoney.api.category.service.CategoryService;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public Page<CategoryResponse> list(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return categoryService.list(jwt, pageable);
    }

    @GetMapping("/{categoryId}")
    public CategoryResponse getById(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID categoryId) {
        return categoryService.getById(jwt, categoryId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CategoryRequest request
    ) {
        return categoryService.create(jwt, request);
    }

    @PutMapping("/{categoryId}")
    public CategoryResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID categoryId,
            @Valid @RequestBody CategoryRequest request
    ) {
        return categoryService.update(jwt, categoryId, request);
    }

    @DeleteMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID categoryId) {
        categoryService.delete(jwt, categoryId);
    }

    @GetMapping("/totals")
    public CategorySummaryResponse getTotals(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") String month,
            @RequestParam(required = false) com.guiamoney.api.category.domain.CategoryType type
    ) {
        return categoryService.getTotals(jwt, month, type);
    }

    @GetMapping("/{categoryId}/totals")
    public java.util.List<CategoryTotalResponse> getCategoryTotals(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID categoryId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") String month
    ) {
        return categoryService.getCategoryTotals(jwt, categoryId, month);
    }
}
