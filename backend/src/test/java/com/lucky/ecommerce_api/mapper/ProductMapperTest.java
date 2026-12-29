package com.lucky.ecommerce_api.mapper;

import com.lucky.ecommerce_api.dto.ProductRequest;
import com.lucky.ecommerce_api.entity.Category;
import com.lucky.ecommerce_api.entity.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductMapperTest {

    private final ProductMapper mapper = new ProductMapper();

    @Test
    void mapsProductFieldsAndNormalizesImageUrl() {
        ProductRequest request = new ProductRequest();
        request.setSku("  ns-001 ");
        request.setName("  Wireless Mouse ");
        request.setDescription("Wireless ergonomic mouse");
        request.setPrice(new BigDecimal("799.00"));
        request.setStockQuantity(12);
        request.setImageUrl(" https://cdn.example.com/mouse.jpg ");

        Product product = mapper.toEntity(request);

        assertEquals("NS-001", product.getSku());
        assertEquals("Wireless Mouse", product.getName());
        assertEquals("https://cdn.example.com/mouse.jpg", product.getImageUrl());
        assertEquals(new BigDecimal("799.00"), product.getPrice());
    }

    @Test
    void rejectsNonHttpsProductImageUrls() {
        ProductRequest request = new ProductRequest();
        request.setSku("NS-002");
        request.setName("Desk Lamp");
        request.setPrice(new BigDecimal("499.00"));
        request.setStockQuantity(5);
        request.setImageUrl("http://example.com/lamp.jpg");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> mapper.toEntity(request)
        );
        assertTrue(exception.getMessage().contains("HTTPS"));
    }

    @Test
    void mapsImageUrlIntoPublicProductResponse() {
        Product product = Product.create(
                "NS-003", "Desk Lamp", "Warm desk lighting",
                new BigDecimal("1299.00"), 7
        );
        product.setImageUrl("https://cdn.example.com/lamp.jpg");
        product.setCategory(Category.create("Home", "Home essentials"));

        var response = mapper.toResponse(product);

        assertEquals("https://cdn.example.com/lamp.jpg", response.getImageUrl());
        assertEquals("Home", response.getCategoryName());
    }
}
