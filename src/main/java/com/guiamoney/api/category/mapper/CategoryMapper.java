package com.guiamoney.api.category.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.guiamoney.api.category.domain.Category;
import com.guiamoney.api.category.dto.CategoryRequest;
import com.guiamoney.api.category.dto.CategoryResponse;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    
    @Mapping(source = "user.id", target = "userId")
    CategoryResponse toResponse(Category category);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Category toEntity(CategoryRequest request);
}

