package com.devconnect.DevConnect.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Thrown when a create/update would break a uniqueness rule (e.g. duplicate email).
 * Returned as HTTP 409 with the message in the error body, without a global exception handler.
 */
public class DuplicateResourceException extends ResponseStatusException {

    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}