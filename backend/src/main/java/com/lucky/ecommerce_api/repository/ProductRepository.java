
package com.lucky.ecommerce_api.repository;

import com.lucky.ecommerce_api.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, Long id);

    @EntityGraph(attributePaths = "category")
    Page<Product> findByActiveTrueAndCategory_ActiveTrue(Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Page<Product> findByCategory_IdAndActiveTrueAndCategory_ActiveTrue(
            Long categoryId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = "category")
    @Query("""
            SELECT p FROM Product p JOIN p.category c
            WHERE p.active = true AND c.active = true
              AND (:query IS NULL OR
                   LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR
                   LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :query, '%')) OR
                   LOWER(p.sku) LIKE LOWER(CONCAT('%', :query, '%')) OR
                   LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%')))
              AND (:categoryId IS NULL OR c.id = :categoryId)
              AND (:minPrice IS NULL OR p.price >= :minPrice)
              AND (:maxPrice IS NULL OR p.price <= :maxPrice)
              AND (:inStock = false OR p.stockQuantity > 0)
            """)
    Page<Product> searchCatalog(
            @Param("query") String query,
            @Param("categoryId") Long categoryId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("inStock") boolean inStock,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :productId")
    Optional<Product> findByIdForUpdate(@Param("productId") Long productId);
}
