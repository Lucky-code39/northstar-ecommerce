
package com.lucky.ecommerce_api.service;

import com.lucky.ecommerce_api.dto.ProductRequest;
import com.lucky.ecommerce_api.dto.ProductResponse;
import com.lucky.ecommerce_api.entity.Category;
import com.lucky.ecommerce_api.entity.Product;
import com.lucky.ecommerce_api.exception.CategoryNotFoundException;
import com.lucky.ecommerce_api.exception.DuplicateSkuException;
import com.lucky.ecommerce_api.exception.InactiveCategoryException;
import com.lucky.ecommerce_api.exception.ProductNotFoundException;
import com.lucky.ecommerce_api.exception.PersistenceExceptionTranslator;
import com.lucky.ecommerce_api.mapper.ProductMapper;
import com.lucky.ecommerce_api.repository.CategoryRepository;
import com.lucky.ecommerce_api.repository.ProductRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Set;

@Service
public class ProductService {

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("name", "price", "createdAt");

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final PersistenceExceptionTranslator persistenceExceptionTranslator;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ProductMapper productMapper,
            PersistenceExceptionTranslator persistenceExceptionTranslator
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productMapper = productMapper;
        this.persistenceExceptionTranslator = persistenceExceptionTranslator;
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {

        Product product = productMapper.toEntity(request);

        validateProduct(product);

        if (productRepository.existsBySku(product.getSku())) {
            throw new DuplicateSkuException(product.getSku());
        }

        Category category = getActiveCategory(request.getCategoryId());
        product.setCategory(category);

        Product savedProduct;

        try {
            savedProduct = productRepository.saveAndFlush(product);
        } catch (DataIntegrityViolationException exception) {
            throw persistenceExceptionTranslator.translateDuplicate(
                    "Product", "uk_products_sku", exception
            );
        }

        return productMapper.toResponse(savedProduct);
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        Product updatedData = productMapper.toEntity(request);

        validateProduct(updatedData);

        if (productRepository.existsBySkuAndIdNot(updatedData.getSku(), id)) {
            throw new DuplicateSkuException(updatedData.getSku());
        }

        Category category = getActiveCategory(request.getCategoryId());

        existingProduct.setSku(updatedData.getSku());
        existingProduct.setName(updatedData.getName());
        existingProduct.setDescription(updatedData.getDescription());
        existingProduct.setPrice(updatedData.getPrice());
        existingProduct.setStockQuantity(updatedData.getStockQuantity());
        existingProduct.setImageUrl(updatedData.getImageUrl());
        existingProduct.setCategory(category);

        try {
            existingProduct = productRepository.saveAndFlush(existingProduct);
        } catch (DataIntegrityViolationException exception) {
            throw persistenceExceptionTranslator.translateDuplicate(
                    "Product", "uk_products_sku", exception
            );
        }

        return productMapper.toResponse(existingProduct);
    }

    @Transactional
    public ProductResponse deactivateProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        product.setActive(false);

        return productMapper.toResponse(product);
    }

    @Transactional
    public ProductResponse activateProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (!product.getCategory().isActive()) {
            throw new InactiveCategoryException(product.getCategory().getId());
        }

        product.setActive(true);

        return productMapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(
            int page, int size, String sortBy, String direction
    ) {
        Pageable pageable = createPageable(page, size, sortBy, direction);

        return productRepository
                .findByActiveTrueAndCategory_ActiveTrue(pageable)
                .map(productMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> searchCatalog(
            String query, Long categoryId, BigDecimal minPrice,
            BigDecimal maxPrice, boolean inStock,
            int page, int size, String sortBy, String direction
    ) {
        if (minPrice != null && minPrice.signum() < 0) {
            throw new IllegalArgumentException("Minimum price cannot be negative");
        }
        if (maxPrice != null && maxPrice.signum() < 0) {
            throw new IllegalArgumentException("Maximum price cannot be negative");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("Minimum price cannot exceed maximum price");
        }
        Pageable pageable = createPageable(page, size, sortBy, direction);
        String normalizedQuery = (query == null || query.isBlank()) ? null : query.trim();
        return productRepository.searchCatalog(
                normalizedQuery, categoryId, minPrice, maxPrice, inStock, pageable
        ).map(productMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {

        Product product = productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (!product.getCategory().isActive()) {
            throw new ProductNotFoundException(id);
        }

        return productMapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategory(
            Long categoryId, int page, int size,
            String sortBy, String direction
    ) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));

        if (!category.isActive()) {
            throw new CategoryNotFoundException(categoryId);
        }

        Pageable pageable = createPageable(page, size, sortBy, direction);

        return productRepository
                .findByCategory_IdAndActiveTrueAndCategory_ActiveTrue(
                        categoryId, pageable
                )
                .map(productMapper::toResponse);
    }

    private Pageable createPageable(
            int page, int size, String sortBy, String direction
    ) {
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid product sort field: " + sortBy
            );
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Sort direction must be 'asc' or 'desc'"
            );
        }

        return PageRequest.of(
                page, size, Sort.by(sortDirection, sortBy)
        );
    }

    private Category getActiveCategory(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));

        if (!category.isActive()) {
            throw new InactiveCategoryException(categoryId);
        }

        return category;
    }

    private void validateProduct(Product product) {

        if (product.getSku() == null || product.getSku().isBlank()) {
            throw new IllegalArgumentException("Product SKU cannot be blank");
        }

        if (product.getName() == null || product.getName().isBlank()) {
            throw new IllegalArgumentException("Product name cannot be blank");
        }
    }
}
