
package com.lucky.ecommerce_api.mapper;

import com.lucky.ecommerce_api.dto.ProductRequest;
import com.lucky.ecommerce_api.dto.ProductResponse;
import com.lucky.ecommerce_api.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequest request) {
        Product product = Product.create(
                request.getSku().trim().toUpperCase(),
                request.getName().trim(),
                request.getDescription(),
                request.getPrice(),
                request.getStockQuantity()
        );
        product.setImageUrl(normalizeImageUrl(request.getImageUrl()));
        return product;
    }

    private String normalizeImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) return null;
        String normalized = imageUrl.trim();
        if (!normalized.startsWith("https://")) {
            throw new IllegalArgumentException("Product image URL must use HTTPS");
        }
        return normalized;
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.isActive(),
                product.getImageUrl(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
