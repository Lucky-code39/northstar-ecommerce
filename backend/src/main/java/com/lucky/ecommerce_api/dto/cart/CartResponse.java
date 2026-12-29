package com.lucky.ecommerce_api.dto.cart;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class CartResponse {

    private final Long cartId;
    private final List<CartItemResponse> items;
    private final Integer totalItems;
    private final BigDecimal totalAmount;
    private final Instant createdAt;
    private final Instant updatedAt;

    public CartResponse(Long cartId, List<CartItemResponse> items,
                        Integer totalItems, BigDecimal totalAmount,
                        Instant createdAt, Instant updatedAt) {
        this.cartId = cartId;
        this.items = List.copyOf(items);
        this.totalItems = totalItems;
        this.totalAmount = totalAmount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getCartId() {
        return cartId;
    }

    public List<CartItemResponse> getItems() {
        return items;
    }

    public Integer getTotalItems() {
        return totalItems;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}