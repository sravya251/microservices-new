package com.microservices.catalog_service.service;

import com.microservices.catalog_service.dto.request.CategoryDto;
import org.springframework.data.domain.Page;



import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface CategoryService {

    List<CategoryDto> findAll();

    Page<CategoryDto> findAllCategory(int page, int size);
    List<CategoryDto> getAllCategories(Integer pageNo, Integer pageSize, String sortBy);



    CategoryDto findById(final Integer categoryId);

    CategoryDto save(final CategoryDto categoryDto);

    CategoryDto update(final CategoryDto categoryDto);

    CategoryDto update(final Integer categoryId, final CategoryDto categoryDto);

    CategoryDto deleteById(final Integer categoryId);

}

