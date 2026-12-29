
package com.lucky.ecommerce_api.exception;

public class InactiveCategoryException extends RuntimeException {

    public InactiveCategoryException(Long categoryId) {
        super("Cannot add a product to inactive category with id: " + categoryId);
    }
}
