package com.microservices.catalog_service.service.impl;


import com.microservices.catalog_service.dto.request.CategoryDto;
import com.microservices.catalog_service.entity.Category;
import com.microservices.catalog_service.exception.wrapper.CategoryNotFoundException;
// import com.microservices.catalog_service.exception.wrapper.CategoryNotFoundException;
import com.microservices.catalog_service.helper.CategoryMappingHelper;
import com.microservices.catalog_service.repository.CategoryRepository;

import com.microservices.catalog_service.repository.CategoryRepositoryPagingAndSorting;
import com.microservices.catalog_service.service.CategoryService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class CategoryServiceImpl implements CategoryService {
    private final ModelMapper modelMapper;

    @Autowired
    private final CategoryRepository categoryRepository;

    @Autowired
    private final CategoryRepositoryPagingAndSorting categoryRepositoryPagingAndSorting;

    @Override
    public List<CategoryDto> findAll() {
        log.info("Category List Service: fetching all categories");

        try {
            // 1. Fetch from database (Blocking call)
            List<Category> categories = categoryRepository.findAll();

            // 2. Map, filter distinct, and collect to list
            List<CategoryDto> categoryDtos = categories.stream()
                    .map(CategoryMappingHelper::map)
                    .distinct() // Note: Requires equals/hashCode in CategoryDto
                    .toList();

            log.info("Categories fetched successfully. Count: {}", categoryDtos.size());
            return categoryDtos;

        } catch (Exception e) {
            log.error("Error while fetching categories: {}", e.getMessage());
            // Mirroring your onErrorResume behavior of returning an empty list
            return Collections.emptyList();
        }
    }


    @Override
    public Page<CategoryDto> findAllCategory(int page, int size) {
        log.info("*** CategoryDto List, service; fetch all categories ***");

        Pageable pageable = PageRequest.of(page, size);
        Page<Category> categoryPage = categoryRepository.findAll(pageable);

        List<CategoryDto> categoryDtos = categoryPage.getContent()
                .stream()
                .map(CategoryMappingHelper::map)
                .distinct()
                .collect(Collectors.toList());

        return new PageImpl<>(categoryDtos, pageable, categoryPage.getTotalElements());
    }


    // Paging and Sorting Categories
    @Override
    public List<CategoryDto> getAllCategories(Integer pageNo, Integer pageSize, String sortBy) {
        Pageable paging = PageRequest.of(pageNo, pageSize, Sort.by(sortBy));

        Page<Category> pagedResult = categoryRepositoryPagingAndSorting.findAllPagedAndSortedCategories(paging);

        if (pagedResult.hasContent()) {
            return pagedResult.getContent()
                    .stream()
                    .map((element) -> modelMapper.map(element, CategoryDto.class))
                    .collect(Collectors.toList());
        } else {
            return new ArrayList<>();
        }
    }


    @Override
    public CategoryDto findById(Integer categoryId) {
        log.info("CategoryDto Service, fetch category by id");
        // return new CategoryDto();
        return categoryRepository.findById(categoryId)
                .map(CategoryMappingHelper::map)
                .orElseThrow(() -> new CategoryNotFoundException(String.format("Category with id[%d] not found", categoryId)));
    }

    
    @Override
    public CategoryDto save(CategoryDto categoryDto) {
        log.info("CategoryDto service: saving category");

        // 1. Map DTO to Entity (Basic fields + Hollow Parent from your helper)
        Category category = CategoryMappingHelper.map(categoryDto);

        try {
            // 2. Fix the Parent relationship to avoid "null value" and "detached entity" errors
            if (category.getParentCategory() != null && category.getParentCategory().getCategoryId() != null) {
                Integer parentId = category.getParentCategory().getCategoryId();

                // Fetch the REAL parent from the DB
                Category managedParent = categoryRepository.findById(parentId)
                        .orElseThrow(() -> new CategoryNotFoundException("Parent category not found with id: " + parentId));

                // Replace the hollow parent with the one from the database
                category.setParentCategory(managedParent);
            }

            // 3. Save the entity
            Category savedCategory = categoryRepository.save(category);

            // 4. Map back to DTO and return
            return CategoryMappingHelper.map(savedCategory);

        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while saving category: {}", e.getMessage());
            throw new CategoryNotFoundException("Bad Request: Data integrity violation", e);
        } catch (Exception e) {
            log.error("Unexpected error saving category", e);
            throw e;
        }
    }
    


    @Override
    public CategoryDto update(CategoryDto categoryDto) {
        log.info("CategoryDto Service, update category id: {}", categoryDto.getCategoryId());
        try {
            // 1. Fetch the existing category from DB
            Category existingCategory = categoryRepository.findById(categoryDto.getCategoryId())
                    .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + categoryDto.getCategoryId()));

            // 2. Copy basic properties (skipping ID and relationship)
            // Note: imageUrl and categoryTitle will be overwritten if null in DTO. 
            // Use manual null checks if you want a "patch" update.
            BeanUtils.copyProperties(categoryDto, existingCategory, "categoryId", "parentCategory");

            // 3. Handle Parent Category (The Fix)
            if (categoryDto.getParentCategoryDto() != null) {
                Integer parentId = categoryDto.getParentCategoryDto().getCategoryId();

                if (parentId != null) {
                    // Fetch the REAL parent from DB. 
                    // This ensures we have the title and avoid "detached entity" errors.
                    Category managedParent = categoryRepository.findById(parentId)
                            .orElseThrow(() -> new CategoryNotFoundException("Parent Category not found with id: " + parentId));
                    
                    existingCategory.setParentCategory(managedParent);
                } else {
                    // If no ID is provided, but a parent object exists, 
                    // it might be a request to create a new parent or clear the link.
                    // For safety, if you want to clear the parent, set to null:
                    // existingCategory.setParentCategory(null);
                }
            }

            // 4. Save and return
            Category updatedCategory = categoryRepository.save(existingCategory);
            return CategoryMappingHelper.map(updatedCategory);

        } catch (CategoryNotFoundException e) {
            log.error("Update failed: {}", e.getMessage());
            throw e;
        } catch (DataIntegrityViolationException e) {
            log.error("Error updating category: Data integrity violation", e);
            throw new RuntimeException("Data integrity violation: Check for null titles or duplicate names", e);
        } catch (Exception e) {
            log.error("Error updating category", e);
            throw new RuntimeException("An unexpected error occurred during update", e);
        }
    }
    
    

    @Override
    @Transactional
    public CategoryDto deleteById(Integer categoryId) {
        log.info("Service: Fetching and deleting category ID: {}", categoryId);

        // 1. Fetch the category before it's gone
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + categoryId));

        // 2. Map to DTO (using the recursive mapper to capture the deleted tree structure)
        CategoryDto deletedData = CategoryMappingHelper.mapCategory(category, true);

        try {
            // 3. Perform the actual deletion
            categoryRepository.delete(category);
            log.info("Successfully deleted category: {}", deletedData.getCategoryTitle());
            return deletedData;
        } catch (DataIntegrityViolationException e) {
            log.error("Conflict: Cannot delete category with ID {} because it is linked to Catalogs.", categoryId);
            throw new RuntimeException("Cannot delete category; please remove associated catalogs first.", e);
        }
    }


	@Override
	public CategoryDto update(Integer categoryId, CategoryDto categoryDto) {
    	log.info("CategoryDto Service: Updating category with id: {}", categoryId);

        try {
            // 1. Fetch the actual Entity from DB (not the DTO) 
            Category existingCategory = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new CategoryNotFoundException(
                        String.format("Category with id [%d] not found.", categoryId)));

            // 2. Perform a "Partial Update"
            // Only update fields if they are actually provided in the request DTO
            if (categoryDto.getCategoryTitle() != null) {
                existingCategory.setCategoryTitle(categoryDto.getCategoryTitle());
            }
            
            if (categoryDto.getImageUrl() != null) {
                existingCategory.setImageUrl(categoryDto.getImageUrl());
            }

            // 3. Handle Parent Category relationship
            if (categoryDto.getParentCategoryDto() != null) {
                // Map the parent DTO to a Category entity
                Category parent = CategoryMappingHelper.map(categoryDto.getParentCategoryDto());
                existingCategory.setParentCategory(parent);
            }

            // 4. Save the tracked entity
            Category updatedCategory = categoryRepository.save(existingCategory);

            return CategoryMappingHelper.map(updatedCategory);

        } catch (CategoryNotFoundException e) {
            log.error("Update failed: {}", e.getMessage());
            throw e; 
        } catch (DataIntegrityViolationException e) {
            log.error("Database constraint violation while updating category id [{}]", categoryId, e);
            throw new RuntimeException("Data integrity violation: " + e.getMostSpecificCause().getMessage());
        } catch (Exception e) {
            log.error("Unexpected error updating category id [{}]", categoryId, e);
            throw new RuntimeException("An unexpected error occurred during update");
        }
    }

}

