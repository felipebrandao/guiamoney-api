package com.guiamoney.api.category.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.guiamoney.api.category.domain.Category;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    Page<Category> findByUserId(UUID userId, Pageable pageable);

    Optional<Category> findByIdAndUserId(UUID id, UUID userId);
}
