package com.lucky.ecommerce_api.dto.cart;

import java.math.BigDecimal;

public class CartItemResponse {

    private final Long id;
    private final Long productId;
    private final String productName;
    private final String sku;
    private final String imageUrl;
    private final BigDecimal price;
    private final Integer quantity;
    private final BigDecimal subtotal;

    public CartItemResponse(Long id, Long productId, String productName,
                            String sku, String imageUrl, BigDecimal price,
                            Integer quantity, BigDecimal subtotal) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.imageUrl = imageUrl;
        this.price = price;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getSku() {
        return sku;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}