package com.microservices.catalog_service.helper;

import com.microservices.catalog_service.dto.request.CatalogsDto;
import com.microservices.catalog_service.dto.request.CategoryDto;
import com.microservices.catalog_service.entity.Category;
import com.microservices.catalog_service.entity.Catalog;

public interface CatalogMappingHelper {
	static CatalogsDto mapSubCategories(final Catalog catalog) {
        if (catalog == null) return null;

        return CatalogsDto.builder()
                .catalogId(catalog.getCatalogId())
                .catalogTitle(catalog.getCatalogTitle())
                .imageUrl(catalog.getImageUrl())
                .sku(catalog.getSku())
                .priceUnit(catalog.getPriceUnit())
                .quantity(catalog.getQuantity())
                // Safe: CategoryMappingHelper.mapCategory should handle null category internally
                .categoryDto(catalog.getCategory() != null ? 
                        CategoryMappingHelper.mapCategory(catalog.getCategory(), true) : null)
                .build();
    }

    // 2. Map Entity to DTO (Summary View)
    static CatalogsDto map(final Catalog catalog) {
        if (catalog == null) return null;

        return CatalogsDto.builder()
                .catalogId(catalog.getCatalogId())
                .catalogTitle(catalog.getCatalogTitle())
                .imageUrl(catalog.getImageUrl())
                .sku(catalog.getSku())
                .priceUnit(catalog.getPriceUnit())
                .quantity(catalog.getQuantity())
                // Fix: Check if category is null before accessing its properties
                .categoryDto(catalog.getCategory() != null ?
                        CategoryDto.builder()
                                .categoryId(catalog.getCategory().getCategoryId())
                                .categoryTitle(catalog.getCategory().getCategoryTitle())
                                .imageUrl(catalog.getCategory().getImageUrl())
                                .build() : null)
                .build();
    }

    // 3. Map DTO to Entity (Saving/Updating)
    static Catalog map(final CatalogsDto catalogsDto) {
        if (catalogsDto == null) return null;

        return Catalog.builder()
                .catalogId(catalogsDto.getCatalogId())
                .catalogTitle(catalogsDto.getCatalogTitle())
                .imageUrl(catalogsDto.getImageUrl())
                .sku(catalogsDto.getSku())
                .priceUnit(catalogsDto.getPriceUnit())
                .quantity(catalogsDto.getQuantity())
                // Fix: Check if categoryDto is null before building the Entity
                .category(catalogsDto.getCategoryDto() != null ?
                        Category.builder()
                                .categoryId(catalogsDto.getCategoryDto().getCategoryId())
                                .categoryTitle(catalogsDto.getCategoryDto().getCategoryTitle())
                                .imageUrl(catalogsDto.getCategoryDto().getImageUrl())
                                .build() : null)
                .build();
    }


}


