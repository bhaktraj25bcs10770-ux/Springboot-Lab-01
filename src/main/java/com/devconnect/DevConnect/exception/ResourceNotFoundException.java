package com.devconnect.DevConnect.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Thrown when a resource does not exist. As a ResponseStatusException it is returned as
 * HTTP 404 with the message in the error body, without needing a global exception handler.
 */
public class ResourceNotFoundException extends ResponseStatusException {

    /** The type of resource that was not found (e.g., "Developer", "Project", "Skill"). */
    private final String resourceName;

    /** The name of the field used to look up the resource (e.g., "id", "email"). */
    private final String fieldName;

    /** The value that was searched (e.g., 999, "alice@example.com"). */
    private final Object fieldValue;

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(HttpStatus.NOT_FOUND,
                String.format("%s not found with %s : %s", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    public String getResourceName() {
        return resourceName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public Object getFieldValue() {
        return fieldValue;
    }
}