package com.example.smartexpensetracker.exception;

/*
 * Custom exception thrown when a requested resource is not found.
 * Extends RuntimeException, so it is an unchecked exception.
 * Typically used to signal that an entity (e.g., User, Expense) does not exist in the database.
 */
public class ResourceNotFoundException extends RuntimeException {

    /*
     * Constructor to create a ResourceNotFoundException with a specific message.
     *
     * @param message The error message describing which resource was not found
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
