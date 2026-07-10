package com.interswitch.capstone.application.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when authorization is not found.
 */
public class AuthorizationNotFoundException extends CapstoneException {

    public AuthorizationNotFoundException(String authorizationCode) {
        super("Authorization not found: " + authorizationCode, HttpStatus.NOT_FOUND, "AUTHORIZATION_NOT_FOUND");
    }
}
