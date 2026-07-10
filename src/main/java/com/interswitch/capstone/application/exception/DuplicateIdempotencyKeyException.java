package com.interswitch.capstone.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when idempotency key already exists.
 */
public class DuplicateIdempotencyKeyException extends CapstoneException {

    public DuplicateIdempotencyKeyException(String idempotencyKey) {
        super("Request with this idempotency key already processed: " + idempotencyKey, HttpStatus.CONFLICT, "DUPLICATE_IDEMPOTENCY_KEY");
    }
}
