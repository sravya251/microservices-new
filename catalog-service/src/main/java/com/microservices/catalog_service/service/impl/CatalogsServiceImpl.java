package com.microservices.catalog_service.service.impl;

import java.util.List;
import java.util.Optional;

import com.microservices.catalog_service.dto.request.CatalogsDto;
import com.microservices.catalog_service.dto.request.CategoryDto;
import com.microservices.catalog_service.entity.Catalog;
import com.microservices.catalog_service.exception.wrapper.CatalogNotFoundException;
import com.microservices.catalog_service.helper.CatalogMappingHelper;
import com.microservices.catalog_service.repository.CatalogsRepository;
import com.microservices.catalog_service.service.CatalogsService;

import jakarta.transaction.Transactional;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;


import com.microservices.catalog_service.entity.Category;

import com.microservices.catalog_service.exception.wrapper.CategoryNotFoundException;

import com.microservices.catalog_service.repository.CategoryRepository;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

@Slf4j
@RequiredArgsConstructor
@Service
public class CatalogsServiceImpl implements CatalogsService {

    @Autowired
    private final CatalogsRepository catalogsRepository;

    @Autowired
    private final CategoryRepository categoryRepository;

    @Override
    public Flux<List<CatalogsDto>> findAll() {
        log.info("CatalogsDto List, service, fetch all catalogs");
        return Flux.fromIterable(catalogsRepository.findAll())
                .map(CatalogMappingHelper::map)
                // collectList turns the individual Flux items back into a single List
                .collectList() 
                .flux()
                .onErrorResume(throwable -> {
                    log.error("Error while fetching catalogs: {}", throwable.getMessage());
                    return Flux.empty();
                });
    }
    
    @Override
    public CatalogsDto findById(Integer catalogId) {
        log.info("Fetching catalog details for ID: {}", catalogId);
        
        return catalogsRepository.findById(catalogId)
                // Use the mapper that includes sub-categories (true) 
                // to show the full 'Worship of Gods' list
                .map(CatalogMappingHelper::mapSubCategories) 
                .orElseThrow(() -> new CatalogNotFoundException(
                    String.format("Catalog with id [%d] not found", catalogId)));
    }
   
    @Override
    @Transactional // Critical for ensuring all categories and the catalog save together or not at all
    public CatalogsDto save(CatalogsDto catalogDto) {
        log.info("CatalogsDto, service; save catalog for SKU: {}", catalogDto.getSku());
        try {
            // 1. Validate SKU Uniqueness
            if (catalogsRepository.existsBySku(catalogDto.getSku())) {
                log.warn("SKU collision detected: {}", catalogDto.getSku());
                throw new RuntimeException("Catalogs with SKU already exists: " + catalogDto.getSku());
            }
            // 2. Resolve Category Hierarchy 
            // Handles Parent -> Main Category -> Subcategories recursively
            Category category = getOrCreateCategory(catalogDto.getCategoryDto());
            // 3. Map DTO to Entity
            // Ensure CatalogMappingHelper.map(catalogDto) does NOT internally map the category
            Catalog catalog = CatalogMappingHelper.map(catalogDto);
            // 4. Link the resolved category to the catalog
            catalog.setCategory(category);
            // 5. Persist the Catalog
            Catalog savedCatalog = catalogsRepository.save(catalog);
            log.info("Successfully saved catalog with ID: {}", savedCatalog.getCatalogId());

            return CatalogMappingHelper.map(savedCatalog);

        } catch (DataIntegrityViolationException e) {
            log.error("Database error while saving catalog: {}", e.getMessage());
            throw new CatalogNotFoundException("Error saving catalog: Data integrity violation (check for duplicate titles or missing fields)", e);
        } catch (RuntimeException e) {
            log.error("Service error while saving catalog: {}", e.getMessage());
            // Pass the specific message (e.g., "SKU already exists") to the exception
            throw new CatalogNotFoundException(e.getMessage(), e);
        }
    }



    @Override
    @Transactional
    public CatalogsDto update(CatalogsDto catalogDto) {
    	log.info("Updating catalog ID: {}", catalogDto.getCatalogId());

        // 1. Fetch the existing entity
        Catalog existingCatalogs = catalogsRepository.findById(catalogDto.getCatalogId())
                .orElseThrow(() -> new CatalogNotFoundException("Catalog not found with id: " + catalogDto.getCatalogId()));

        BeanUtils.copyProperties(catalogDto, existingCatalogs, "catalogId", "category");

        // Handle category update
        if (catalogDto.getCategoryDto() != null) {
            // This handles: existing by ID, existing by Title, or creating a new one
            Category category = getOrCreateCategory(catalogDto.getCategoryDto());
            existingCatalogs.setCategory(category);
        }
     // 4. Persist and Map back to DTO
        Catalog updatedCatalog = catalogsRepository.save(existingCatalogs);
        log.info("Successfully updated catalog SKU: {}", updatedCatalog.getSku());
        
        return CatalogMappingHelper.map(updatedCatalog);
    }


    @Override
    @Transactional // Ensures the hierarchy is saved before the catalog is updated
    public CatalogsDto update(Integer catalogId, CatalogsDto catalogDto) {
        log.info("Updating catalog with ID: {}", catalogId);

        // 1. Fetch the existing entity from DB
        Catalog existingCatalog = catalogsRepository.findById(catalogId)
                .orElseThrow(() -> new CatalogNotFoundException("Catalog not found with id: " + catalogId));

        // 2. Update basic fields (SKU, Title, Price, etc.)
        // We ignore "catalogId" and "category" to handle them manually and safely
        BeanUtils.copyProperties(catalogDto, existingCatalog, "catalogId", "category");

        // 3. Smart Category Update
        // Using the recursive helper allows updating by name OR by ID
        if (catalogDto.getCategoryDto() != null) {
            Category category = getOrCreateCategory(catalogDto.getCategoryDto());
            existingCatalog.setCategory(category);
        }

        // 4. Persist and return the updated DTO
        Catalog updatedCatalog = catalogsRepository.save(existingCatalog);
        log.info("Successfully updated catalog SKU: {}", updatedCatalog.getSku());

        return CatalogMappingHelper.map(updatedCatalog);
    }

    @Override
    @Transactional
    public CatalogsDto deleteById(Integer catalogId) {
    	log.info("Deleting and returning catalog with ID: {}", catalogId);

        // 1. Fetch the data before deleting
        Catalog catalog = catalogsRepository.findById(catalogId)
                .orElseThrow(() -> new CatalogNotFoundException(
                    String.format("Catalog with id [%d] not found", catalogId)));

        // 2. Map to DTO so we can return it after the record is gone
        CatalogsDto deletedData = CatalogMappingHelper.map(catalog);

        // 3. Delete from database
        catalogsRepository.delete(catalog);
        
        log.info("Successfully deleted catalog SKU: {}", deletedData.getSku());
        return deletedData;
    }

    private Category getOrCreateCategory(CategoryDto dto) {
    	// Step 0: Guard Clause against NPE
        if (dto == null || dto.getCategoryTitle() == null) {
            return null;
        }

        // Step 1: Handle parent category if present
        Category parentCategory = null;
        if (dto.getParentCategoryDto() != null) {
            parentCategory = getOrCreateCategory(dto.getParentCategoryDto());
        }

        /// Step 2: Find or Create the main category
     // We use a final reference for the parent to ensure it's accessible inside the lambda
        final Category parentToLink = parentCategory;

        Category category = categoryRepository.findByCategoryTitle(dto.getCategoryTitle())
                .orElseGet(() -> {
                    log.info("Creating new category: {}", dto.getCategoryTitle());
                    Category newCategory = Category.builder()
                            .categoryTitle(dto.getCategoryTitle())
                            .imageUrl(dto.getImageUrl())
                            .parentCategory(parentToLink)
                            .build();
                    return categoryRepository.save(newCategory);
                });

     // Step 3: Handle subcategories if present
        if (dto.getSubCategoriesDtos() != null) {
            dto.getSubCategoriesDtos().stream()
                .filter(subDto -> subDto != null && subDto.getCategoryTitle() != null)
                .forEach(subDto -> {
                    // Check if subcategory already exists to avoid duplicates
                    categoryRepository.findByCategoryTitle(subDto.getCategoryTitle())
                        .ifPresentOrElse(
                            existing -> log.debug("Sub-category {} already exists", existing.getCategoryTitle()),
                            () -> {
                                Category subCategory = Category.builder()
                                        .categoryTitle(subDto.getCategoryTitle())
                                        .imageUrl(subDto.getImageUrl())
                                        .parentCategory(category) // Linked to the category from Step 2
                                        .build();
                                categoryRepository.save(subCategory);
                            }
                        );
                });
        }
        return category;
    }


}

