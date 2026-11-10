
package com.gamestore.common.exception;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.MethodArgumentNotValidException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handle ResponseStatusException
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleResponseStatus(
        ResponseStatusException exception
    ) {
        HttpStatus status = HttpStatus.valueOf(
            exception.getStatusCode().value()
        );

        return buildResponse(
            status,
            status.getReasonPhrase().toUpperCase(),
            exception.getReason()
        );
    }

    // Handle duplicate resources
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiErrorResponse> handleConflict(
        ConflictException exception
    ) {
        return buildResponse(
            HttpStatus.CONFLICT,
            "CONFLICT",
            exception.getMessage()
        );
    }

    // Handle resource not found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
        ResourceNotFoundException exception
    ) {
        return buildResponse(
            HttpStatus.NOT_FOUND,
            "NOT_FOUND",
            exception.getMessage()
        );
    }

    // Handle validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
        MethodArgumentNotValidException exception
    ) {
        String message = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .findFirst()
            .map(error -> error.getDefaultMessage())
            .orElse("Invalid request data.");

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "BAD_REQUEST",
            message
        );
    }

    // Handle unexpected errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneral(
        Exception exception
    ) {
        return buildResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "INTERNAL_SERVER_ERROR",
            "An unexpected error occurred."
        );
    }

    private ResponseEntity<ApiErrorResponse> buildResponse(
        HttpStatus status,
        String error,
        String message
    ) {
        return ResponseEntity.status(status).body(
            new ApiErrorResponse(
                status.value(),
                error,
                message,
                Instant.now()
            )
        );
    }
}
