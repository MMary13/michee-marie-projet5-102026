package com.oc.projet5webapp.exception;

import com.oc.projet5webapp.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global exception handler for REST controllers.
 * <p>
 * Centralizes exception handling and provides consistent HTTP error responses
 * across all controllers.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LogManager.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles exceptions raised when a resource already exists.
     *
     * @param exception the exception containing the error message
     * @param request the HTTP request that triggered the exception
     * @return a response with HTTP status 409 Conflict
     */
    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyExistsException(ResourceAlreadyExistsException exception,
            HttpServletRequest request) {

        logger.warn("{} - Resource already exists", request.getRequestURI());
        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request
        );
    }

    /**
     * Handles exceptions raised when a requested resource cannot be found.
     *
     * @param exception the exception containing the error message
     * @param request the HTTP request that triggered the exception
     * @return a response with HTTP status 404 Not Found
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFoundException(ResourceNotFoundException exception,
            HttpServletRequest request) {

        logger.warn("{} - Resource not found: {}", request.getRequestURI(), exception.getMessage());
        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request
        );
    }
    /**
     * Handles exceptions raised when the request body cannot be read or
     * deserialized.
     *
     * @param exception the exception containing details about the invalid request body
     * @param request the HTTP request that triggered the exception
     * @return a response with HTTP status 400 Bad Request
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequestBody(HttpMessageNotReadableException exception,
            HttpServletRequest request) {

        logger.warn("{} - Invalid request body", request.getRequestURI());
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid request body",
                request
        );
    }

    /**
     * Handles unexpected exceptions not covered by other exception handlers.
     *
     * @param exception the unexpected exception
     * @param request the HTTP request that triggered the exception
     * @return a response with HTTP status 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception exception, HttpServletRequest request) {

        logger.error("Unexpected error while processing {}", request.getRequestURI(), exception);
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred",
                request
        );
    }

    /**
     * Handles validation errors raised when request body fields fail validation constraints.
     *
     * @param exception the exception containing the validation errors
     * @param request the HTTP request that triggered the exception
     * @return a response with HTTP status 400 Bad Request containing the validation errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException exception,
            HttpServletRequest request) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        logger.warn("{} - Validation failed: {}", request.getRequestURI(), message);

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed: " + message,
                request
        );
    }

    /**
     * Builds a standardized error response.
     *
     * @param status the HTTP status to return
     * @param message the error message to include in the response
     * @param request the HTTP request associated with the error
     * @return a response entity containing the error details
     */
    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI()
        );

        return ResponseEntity.status(status).body(error);
    }
}

