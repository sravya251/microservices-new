package com.microservices.catalog_service.helper;

import com.microservices.catalog_service.dto.request.CategoryDto;
import com.microservices.catalog_service.entity.Category;


import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public interface CategoryMappingHelper {

	    // 1. Simple Entity to DTO (Single level parent)
	    static CategoryDto map(final Category category) {
	        if (category == null) return null;

	        return CategoryDto.builder()
	                .categoryId(category.getCategoryId())
	                .categoryTitle(category.getCategoryTitle())
	                .imageUrl(category.getImageUrl())
	                // Only build the parent DTO if a real parent exists
	                .parentCategoryDto(category.getParentCategory() != null ? 
	                    CategoryDto.builder()
	                        .categoryId(category.getParentCategory().getCategoryId())
	                        .categoryTitle(category.getParentCategory().getCategoryTitle())
	                        .imageUrl(category.getParentCategory().getImageUrl())
	                        .build() : null)
	                .build();
	    }

	    // 2. Simple DTO to Entity (Single level parent)
	    static Category map(CategoryDto categoryDto) {
	        if (categoryDto == null) return null;

	        return Category.builder()
	                .categoryId(categoryDto.getCategoryId())
	                .categoryTitle(categoryDto.getCategoryTitle())
	                .imageUrl(categoryDto.getImageUrl())
	                // Only build the parent Entity if a real parent DTO exists
	                .parentCategory(categoryDto.getParentCategoryDto() != null ?
	                    Category.builder()
	                        .categoryId(categoryDto.getParentCategoryDto().getCategoryId())
	                        .categoryTitle(categoryDto.getParentCategoryDto().getCategoryTitle())
	                        .imageUrl(categoryDto.getParentCategoryDto().getImageUrl())
	                        .build() : null)
	                .build();
	    }

	    // 3. Full Recursive Mapping (Including Sub-categories)
	    static CategoryDto mapCategory(Category category, boolean includeSubCategories) {
	        if (category == null) return null;

	        Set<CategoryDto> subCategories = null;
	        if (includeSubCategories && category.getSubCategories() != null) {
	            subCategories = category.getSubCategories().stream()
	                    .map(sub -> mapCategory(sub, false)) // Recursive step
	                    .collect(Collectors.toSet());
	        }

	        return CategoryDto.builder()
	                .categoryId(category.getCategoryId())
	                .categoryTitle(category.getCategoryTitle())
	                .imageUrl(category.getImageUrl())
	                // Safe mapping for parent to avoid infinite loops
	                .parentCategoryDto(category.getParentCategory() != null ? 
	                    map(category.getParentCategory()) : null)
	                .subCategoriesDtos(subCategories)
	                .build();
	    }
	

}

