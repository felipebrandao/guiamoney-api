package com.guiamoney.api.category.service;

import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.guiamoney.api.category.domain.Category;
import com.guiamoney.api.category.dto.CategoryRequest;
import com.guiamoney.api.category.dto.CategoryResponse;
import com.guiamoney.api.category.repository.CategoryRepository;
import com.guiamoney.api.shared.exception.ConflictException;
import com.guiamoney.api.shared.exception.ResourceNotFoundException;
import com.guiamoney.api.user.domain.User;
import com.guiamoney.api.user.service.UserService;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserService userService;

    public CategoryService(CategoryRepository categoryRepository, UserService userService) {
        this.categoryRepository = categoryRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public Page<CategoryResponse> list(Jwt jwt, Pageable pageable) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        return categoryRepository.findByUserId(currentUser.getId(), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Jwt jwt, UUID categoryId) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        Category category = categoryRepository.findByIdAndUserId(categoryId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return toResponse(category);
    }

    @Transactional
    public CategoryResponse create(Jwt jwt, CategoryRequest request) {
        User currentUser = userService.resolveOrCreateFromJwt(jwt);
        Category category = new Category();
        category.setUser(currentUser);
        applyChanges(category, request);
        try {
            return toResponse(categoryRepository.save(category));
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
            return toResponse(categoryRepository.save(category));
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

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getUser().getId(),
                category.getName(),
                category.getType(),
                category.getColor(),
                category.getIcon(),
                category.isActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
