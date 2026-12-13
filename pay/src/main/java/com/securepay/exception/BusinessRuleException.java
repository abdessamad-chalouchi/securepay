package com.securepay.exception;

import org.springframework.http.HttpStatus;

// 400: invalid input or broken business rule
public class BusinessRuleException extends ApiException {
    public BusinessRuleException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
    // 404: resource doesn't exist
    public static class ResourceNotFoundException extends ApiException {
        public ResourceNotFoundException(String resource, Object id) {
            super(HttpStatus.NOT_FOUND, resource + " not found: " + id);
        }
    }
    // 409: state conflict (e.g. refunding a payment that is already refunded)
    public static class InvalidStateException extends ApiException {
        public InvalidStateException(String message) {
            super(HttpStatus.CONFLICT, message);
        }
    }
}