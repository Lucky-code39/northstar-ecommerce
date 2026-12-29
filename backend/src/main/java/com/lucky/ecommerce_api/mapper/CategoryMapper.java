
package com.lucky.ecommerce_api.mapper;

import com.lucky.ecommerce_api.dto.CategoryRequest;
import com.lucky.ecommerce_api.dto.CategoryResponse;
import com.lucky.ecommerce_api.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Category toEntity(CategoryRequest request) {
        Category category = Category.create(
                request.getName().trim(),
                request.getDescription()
        );

        return category;
    }

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.isActive()
        );
    }
}
