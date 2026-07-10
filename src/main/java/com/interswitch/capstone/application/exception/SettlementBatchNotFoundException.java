package com.interswitch.capstone.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when settlement batch is not found.
 */
public class SettlementBatchNotFoundException extends CapstoneException {

    public SettlementBatchNotFoundException(String batchId) {
        super("Settlement batch not found: " + batchId, HttpStatus.NOT_FOUND, "BATCH_NOT_FOUND");
    }
}
