
package com.lucky.ecommerce_api.repository;

import com.lucky.ecommerce_api.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    Page<Order> findByUser_Id(Long userId, Pageable pageable);

    Optional<Order> findByIdAndUser_Id(Long orderId, Long userId);

    boolean existsByOrderNumber(String orderNumber);

    @Query(
            value = "SELECT * FROM orders WHERE id = :orderId FOR UPDATE",
            nativeQuery = true
    )
    Optional<Order> findByIdForUpdate(@Param("orderId") Long orderId);
}
