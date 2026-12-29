package com.lucky.ecommerce_api.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CheckoutRequest {

    @NotBlank(message = "Delivery address is required")
    @Size(
            min = 10,
            max = 500,
            message = "Delivery address must be between 10 and 500 characters"
    )
    private String deliveryAddress;

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }
}