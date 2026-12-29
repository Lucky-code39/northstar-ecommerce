package com.lucky.ecommerce_api.service;

import com.lucky.ecommerce_api.mapper.ProductMapper;
import com.lucky.ecommerce_api.exception.PersistenceExceptionTranslator;
import com.lucky.ecommerce_api.repository.CategoryRepository;
import com.lucky.ecommerce_api.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class ProductServiceSearchValidationTest {

    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(
                mock(ProductRepository.class),
                mock(CategoryRepository.class),
                new ProductMapper(),
                mock(PersistenceExceptionTranslator.class)
        );
    }

    @Test
    void rejectsNegativeMinimumPrice() {
        assertThrows(IllegalArgumentException.class, () -> service.searchCatalog(
                null, null, new BigDecimal("-1"), null,
                false, 0, 12, "createdAt", "desc"
        ));
    }

    @Test
    void rejectsMinimumPriceGreaterThanMaximumPrice() {
        assertThrows(IllegalArgumentException.class, () -> service.searchCatalog(
                null, null, new BigDecimal("500"), new BigDecimal("100"),
                false, 0, 12, "createdAt", "desc"
        ));
    }

    @Test
    void rejectsUnsupportedPageSizes() {
        assertThrows(IllegalArgumentException.class, () -> service.searchCatalog(
                null, null, null, null, false, 0, 101, "createdAt", "desc"
        ));
    }
}
