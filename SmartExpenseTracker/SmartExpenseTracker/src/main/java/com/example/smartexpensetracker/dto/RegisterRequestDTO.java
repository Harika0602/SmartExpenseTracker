package com.example.smartexpensetracker.dto;

/*
 * Data Transfer Object (DTO) for user registration requests.
 * Used to transfer new user data from the client to the backend.
 */
public class RegisterRequestDTO {

    // Username chosen by the new user
    private String username;

    // Password chosen by the new user
    private String password;

    // Role assigned to the user (e.g., ROLE_USER or ROLE_ADMIN)
    private String role;

    // Default constructor (required for frameworks like Spring for JSON deserialization)
    public RegisterRequestDTO() {}

    /*
     * Parameterized constructor to create RegisterRequestDTO with all fields
     *
     * @param username Username of the new user
     * @param password Password of the new user
     * @param role Role assigned to the new user
     */
    public RegisterRequestDTO(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Getter and setter methods

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
