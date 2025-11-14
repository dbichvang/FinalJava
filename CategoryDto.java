package com.tanlinh.shopease.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryDto {
     private UUID id;
     private String name;
     private String code;
     private String description;
     private List<CategoryTypeDto> categoryTypes;

}
