package com.lucky.ecommerce_api.dto.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderResponse {

    private final Long id;
    private final String orderNumber;
    private final String status;
    private final BigDecimal totalAmount;
    private final String deliveryAddress;
    private final List<OrderItemResponse> items;
    private final Instant createdAt;
    private final Instant updatedAt;

    public OrderResponse(
            Long id,
            String orderNumber,
            String status,
            BigDecimal totalAmount,
            String deliveryAddress,
            List<OrderItemResponse> items,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.status = status;
        this.totalAmount = totalAmount;
        this.deliveryAddress = deliveryAddress;
        this.items = List.copyOf(items);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public List<OrderItemResponse> getItems() {
        return items;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}