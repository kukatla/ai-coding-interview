package com.ecommerce.coupon.exception;

/**
 * Thrown when attempting to create a resource whose unique identifier already exists.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
