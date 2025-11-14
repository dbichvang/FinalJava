package com.tanlinh.shopease.mapper;

import com.tanlinh.shopease.dto.CategoryDto;
import com.tanlinh.shopease.entities.Category;
import com.tanlinh.shopease.entities.CategoryType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CategoryMapper {
    @Autowired
    private CategoryTypeMapper categoryTypeMapper;

    public Category mapToCategoryEntity(CategoryDto categoryDto){
        Category category = Category.builder()
                .code(categoryDto.getCode())
                .name(categoryDto.getName())
                .description(categoryDto.getDescription())
                .build();
        if(null != categoryDto.getCategoryTypes()){
            List<CategoryType> categoryTypes = categoryTypeMapper.mapToCategoryTypesList(categoryDto.getCategoryTypes(), category);
            category.setCategoryTypes(categoryTypes);
        }
        return category;
    }
}
