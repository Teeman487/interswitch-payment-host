package com.interswitch.capstone.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when CMS is unavailable.
 */
public class CmsUnavailableException extends CapstoneException {

    public CmsUnavailableException(String message) {
        super("CMS service unavailable: " + message, HttpStatus.SERVICE_UNAVAILABLE, "CMS_UNAVAILABLE");
    }
}
