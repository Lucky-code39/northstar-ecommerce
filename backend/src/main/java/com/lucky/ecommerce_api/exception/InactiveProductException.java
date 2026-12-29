package com.lucky.ecommerce_api.exception;

public class InactiveProductException extends RuntimeException {

    public InactiveProductException(String message) {
        super(message);
    }
}