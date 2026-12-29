package com.lucky.ecommerce_api.service;

import com.lucky.ecommerce_api.dto.CategoryRequest;
import com.lucky.ecommerce_api.dto.CategoryResponse;
import com.lucky.ecommerce_api.entity.Category;
import com.lucky.ecommerce_api.exception.CategoryNotFoundException;
import com.lucky.ecommerce_api.exception.DuplicateCategoryException;
import com.lucky.ecommerce_api.exception.PersistenceExceptionTranslator;
import com.lucky.ecommerce_api.mapper.CategoryMapper;
import com.lucky.ecommerce_api.repository.CategoryRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final PersistenceExceptionTranslator persistenceExceptionTranslator;
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryService(
            CategoryRepository categoryRepository,
            CategoryMapper categoryMapper,
            PersistenceExceptionTranslator persistenceExceptionTranslator
    ) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
        this.persistenceExceptionTranslator = persistenceExceptionTranslator;
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {

        Category category = categoryMapper.toEntity(request);

        if (categoryRepository.existsByName(category.getName())) {
            throw new DuplicateCategoryException(category.getName());
        }

        Category savedCategory;

        try {
            savedCategory = categoryRepository.saveAndFlush(category);
        } catch (DataIntegrityViolationException exception) {
            throw persistenceExceptionTranslator.translateDuplicate(
                    "Category",
                    "uk_categories_name",
                    exception
            );
        }

        return categoryMapper.toResponse(savedCategory);
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        String updatedName = request.getName().trim();

        if (categoryRepository.existsByNameAndIdNot(updatedName, id)) {
            throw new DuplicateCategoryException(updatedName);
        }

        category.setName(updatedName);
        category.setDescription(request.getDescription());

        try {
            category = categoryRepository.saveAndFlush(category);
        } catch (DataIntegrityViolationException exception) {
            throw persistenceExceptionTranslator.translateDuplicate(
                    "Category",
                    "uk_categories_name",
                    exception
            );
        }

        return categoryMapper.toResponse(category);
    }

    @Transactional
    public CategoryResponse deactivateCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        category.setActive(false);

        return categoryMapper.toResponse(category);
    }

    @Transactional
    public CategoryResponse activateCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        category.setActive(true);

        return categoryMapper.toResponse(category);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {

        return categoryRepository.findByActiveTrue()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {

        Category category = categoryRepository.findById(id)
                .filter(Category::isActive)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        return categoryMapper.toResponse(category);
    }
}