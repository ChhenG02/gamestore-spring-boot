package com.gamestore.common.exception;

/**
 * Thrown when a request conflicts with the resource's current state.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
