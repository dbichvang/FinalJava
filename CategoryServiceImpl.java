package com.tanlinh.shopease.services.impls;

import com.tanlinh.shopease.dto.CategoryDto;
import com.tanlinh.shopease.dto.CategoryTypeDto;
import com.tanlinh.shopease.entities.Category;
import com.tanlinh.shopease.entities.CategoryType;
import com.tanlinh.shopease.exceptions.ResourceNotFoundEx;
import com.tanlinh.shopease.mapper.CategoryMapper;
import com.tanlinh.shopease.repositories.CategoryRepository;
import com.tanlinh.shopease.services.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public Page<Category> getAllCategory(Pageable pageable, String search) {
        if (search != null && !search.trim().isEmpty()) {
            return categoryRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(search, search, pageable);
        }
        return categoryRepository.findAll(pageable);
    }

    @Override
    public Category getCategory(UUID categoryId) {
        Optional<Category> category = categoryRepository.findById(categoryId);
        return category.orElse(null);
    }

    @Override
    public Category createCategory(CategoryDto categoryDto) {
        Category category = categoryMapper.mapToCategoryEntity(categoryDto);
        return categoryRepository.save(category);
    }

    @Override
    public Category updateCategory(CategoryDto categoryDto, UUID categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundEx("Category not found with Id " + categoryDto.getId()));

        if (categoryDto.getName() != null) category.setName(categoryDto.getName());
        if (categoryDto.getCode() != null) category.setCode(categoryDto.getCode());
        if (categoryDto.getDescription() != null) category.setDescription(categoryDto.getDescription());

        List<CategoryType> existingTypes = category.getCategoryTypes();
        Map<UUID, CategoryType> existingMap = existingTypes.stream()
                .filter(ct -> ct.getId() != null)
                .collect(Collectors.toMap(CategoryType::getId, ct -> ct));

        List<CategoryType> updatedList = new ArrayList<>();

        if (categoryDto.getCategoryTypes() != null && !categoryDto.getCategoryTypes().isEmpty()) {
            for (CategoryTypeDto typeDto : categoryDto.getCategoryTypes()) {
                if (typeDto.getId() != null && existingMap.containsKey(typeDto.getId())) {
                    CategoryType existing = existingMap.get(typeDto.getId());
                    existing.setCode(typeDto.getCode());
                    existing.setName(typeDto.getName());
                    existing.setDescription(typeDto.getDescription());
                    updatedList.add(existing);
                } else {
                    CategoryType newType = new CategoryType();
                    newType.setCode(typeDto.getCode());
                    newType.setName(typeDto.getName());
                    newType.setDescription(typeDto.getDescription());
                    newType.setCategory(category);
                    updatedList.add(newType);
                }
            }
        }

        // Cập nhật danh sách một cách an toàn (không mất liên kết Hibernate)
        existingTypes.clear();
        existingTypes.addAll(updatedList);

        return categoryRepository.save(category);
    }


    @Override
    public void deleteCategory(UUID categoryId) {
        categoryRepository.deleteById(categoryId);
    }
}
