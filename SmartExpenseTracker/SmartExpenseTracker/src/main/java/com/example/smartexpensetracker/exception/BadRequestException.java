package com.example.smartexpensetracker.exception;

/*
 * Custom exception class representing a "Bad Request" (HTTP 400) scenario.
 * This exception can be thrown when the client sends invalid or incorrect data.
 * Extends RuntimeException, so it is unchecked and can be thrown without being declared.
 */
public class BadRequestException extends RuntimeException {

    /*
     * Constructor to create a BadRequestException with a specific message.
     * @param message The detail message explaining why the exception occurred.
     */
    public BadRequestException(String message) {
        super(message);
    }
}
