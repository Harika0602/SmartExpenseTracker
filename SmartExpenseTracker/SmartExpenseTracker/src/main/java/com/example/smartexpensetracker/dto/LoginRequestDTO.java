package com.example.smartexpensetracker.dto;

/*
 * Data Transfer Object (DTO) for user login requests.
 * Used to transfer login credentials from the client to the backend.
 */
public class LoginRequestDTO {

    // Username of the user attempting to log in
    private String username;

    // Password of the user attempting to log in
    private String password;

    // Default constructor (required for frameworks like Spring)
    public LoginRequestDTO() {}

    /*
     * Parameterized constructor to create LoginRequestDTO with username and password
     * @param username Username of the user
     * @param password Password of the user
     */
    public LoginRequestDTO(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getter and setter methods

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
