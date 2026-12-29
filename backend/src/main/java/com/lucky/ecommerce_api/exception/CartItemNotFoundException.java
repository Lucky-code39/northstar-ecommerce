package com.lucky.ecommerce_api.exception;

public class CartItemNotFoundException extends RuntimeException {

    public CartItemNotFoundException(Long itemId) {
        super("Cart item not found with id: " + itemId);
    }
}