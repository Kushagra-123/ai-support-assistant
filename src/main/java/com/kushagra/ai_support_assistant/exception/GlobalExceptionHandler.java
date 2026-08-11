package com.kushagra.ai_support_assistant.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Handles validation and invalid input exceptions by returning a 400 Bad Request response.
    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            ConstraintViolationException.class,
            IllegalArgumentException.class
    })
    ResponseEntity<ApiError> handleBadRequest(Exception exception) {
        return response(HttpStatus.BAD_REQUEST, "Invalid request", exception.getMessage());
    }

    // Handles service-level failures (e.g., external service unavailable) with a 503 response.
    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<ApiError> handleServiceFailure(IllegalStateException exception) {
        return response(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Service unavailable",
                "The requested operation could not be completed. Please try again later."
        );
    }

    // Catches all unhandled exceptions, logs them, and returns a generic 500 error response.
    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> handleUnexpectedFailure(Exception exception) {
        log.error("Unexpected API failure", exception);
        return response(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error",
                "An unexpected error occurred."
        );
    }

    // Creates a consistent API error response to avoid duplicate response-building code.
    private ResponseEntity<ApiError> response(HttpStatus status, String error, String message) {
        return ResponseEntity.status(status)
                .body(new ApiError(java.time.Instant.now(), status.value(), error, message));
    }
}
