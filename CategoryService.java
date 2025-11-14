package com.tanlinh.shopease.services;

import com.tanlinh.shopease.dto.CategoryDto;
import com.tanlinh.shopease.entities.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    Category getCategory(UUID categoryId);
    Category createCategory(CategoryDto categoryDto);
    Page<Category> getAllCategory(Pageable pageable, String search);
    Category updateCategory(CategoryDto categoryDto, UUID categoryId);
    void deleteCategory(UUID categoryId);

}
