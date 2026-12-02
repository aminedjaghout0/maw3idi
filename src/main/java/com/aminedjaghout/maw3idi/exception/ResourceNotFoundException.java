package com.aminedjaghout.maw3idi.exception;

/** 404 — entity missing, or not owned by the authenticated tenant. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
