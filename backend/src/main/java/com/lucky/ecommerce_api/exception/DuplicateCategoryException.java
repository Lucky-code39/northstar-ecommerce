
package com.lucky.ecommerce_api.exception;

public class DuplicateCategoryException extends RuntimeException {

    public DuplicateCategoryException(String categoryName) {
        super("Category already exists: " + categoryName);
    }
}
