package com.example.smartexpensetracker.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/*
 * Global exception handler for the application.
 * Handles specific custom exceptions and general exceptions, providing
 * structured JSON responses with HTTP status codes, timestamps, and error messages.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    // Logger for recording exception events
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /*
     * Handles ResourceNotFoundException (HTTP 404).
     * Triggered when a requested resource does not exist.
     * @param ex The thrown ResourceNotFoundException
     * @return ResponseEntity with JSON body containing timestamp, status, error, and message
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleNotFound(ResourceNotFoundException ex) {
        logger.warn("Resource not found: {}", ex.getMessage());
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.NOT_FOUND.value());
        body.put("error", "Resource Not Found");
        body.put("message", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    /*
     * Handles BadRequestException (HTTP 400).
     * Triggered when the client sends invalid or incorrect data.
     * @param ex The thrown BadRequestException
     * @return ResponseEntity with JSON body containing timestamp, status, error, and message
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Object> handleBadRequest(BadRequestException ex) {
        logger.warn("Bad request: {}", ex.getMessage());
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request");
        body.put("message", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /*
     * Handles all other uncaught exceptions (HTTP 500).
     * Provides a generic internal server error response.
     * @param ex The thrown Exception
     * @return ResponseEntity with JSON body containing timestamp, status, error, and message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGlobal(Exception ex) {
        logger.error("Internal server error: {}", ex.getMessage(), ex);
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put("error", "Internal Server Error");
        body.put("message", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
