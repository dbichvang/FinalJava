package com.tanlinh.shopease.mapper;

import com.tanlinh.shopease.dto.CategoryTypeDto;
import com.tanlinh.shopease.entities.Category;
import com.tanlinh.shopease.entities.CategoryType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CategoryTypeMapper {


    public List<CategoryType> mapToCategoryTypesList(List<CategoryTypeDto> categoryTypeList, Category category) {
        return categoryTypeList.stream()
                .map(categoryTypeDto -> {
                    CategoryType categoryType = new CategoryType();
                    categoryType.setCode(categoryTypeDto.getCode());
                    categoryType.setName(categoryTypeDto.getName());
                    categoryType.setDescription(categoryTypeDto.getDescription());
                    categoryType.setCategory(category);

                    return categoryType;
                })
                .collect(Collectors.toList());
    }
}
