package com.lucky.ecommerce_api.dto.order;

import java.math.BigDecimal;

public class OrderItemResponse {

    private final Long id;
    private final Long productId;
    private final String productName;
    private final String sku;
    private final BigDecimal unitPrice;
    private final Integer quantity;
    private final BigDecimal subtotal;

    public OrderItemResponse(
            Long id,
            Long productId,
            String productName,
            String sku,
            BigDecimal unitPrice,
            Integer quantity,
            BigDecimal subtotal
    ) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.unitPrice = unitPrice;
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

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}