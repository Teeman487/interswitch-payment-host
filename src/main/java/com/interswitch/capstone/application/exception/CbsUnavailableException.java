package com.interswitch.capstone.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when CBS is unavailable.
 */
public class CbsUnavailableException extends CapstoneException {

    public CbsUnavailableException(String message) {
        super("CBS service unavailable: " + message, HttpStatus.SERVICE_UNAVAILABLE, "CBS_UNAVAILABLE");
    }
}
