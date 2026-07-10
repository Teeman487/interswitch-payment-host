package com.interswitch.capstone.application.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base exception class for Capstone as per LLD.
 */
@Getter
public class CapstoneException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public CapstoneException(String message, HttpStatus status, String code) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public CapstoneException(String message, Throwable cause, HttpStatus status, String code) {
        super(message, cause);
        this.status = status;
        this.code = code;
    }
}
