package com.example.smartexpensetracker.controller;

import com.example.smartexpensetracker.dto.LoginRequestDTO;
import com.example.smartexpensetracker.dto.RegisterRequestDTO;
import com.example.smartexpensetracker.entity.User;
import com.example.smartexpensetracker.security.JwtTokenProvider;
import com.example.smartexpensetracker.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/*
 * Controller responsible for authentication operations.
 * Provides endpoints for:
 * 1. User registration (/api/auth/register)
 * 2. User login (/api/auth/login)
 * Uses UserService for user-related operations, AuthenticationManager for
 * verifying credentials, and JwtTokenProvider for generating JWT tokens.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserService userService; // Service for user registration and retrieval

    @Autowired
    private AuthenticationManager authenticationManager; // Authenticates login credentials

    @Autowired
    private JwtTokenProvider jwtTokenProvider; // Generates JWT tokens for authenticated users

    /*
     * Registers a new user.
     * @param dto DTO containing username, password, and role
     * @return ResponseEntity with registration status, roles, or error message
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequestDTO dto) {
        logger.info("Attempting to register user: {}", dto.getUsername());

        // Call service to register a new user
        User user = userService.registerUser(dto.getUsername(), dto.getPassword(), dto.getRole());

        if (user == null) {
            // Username already exists
            logger.warn("Registration failed. Username {} already exists", dto.getUsername());
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Username already exists"
            ));
        }

        // Successful registration
        logger.info("User {} registered successfully with roles: {}", dto.getUsername(), user.getRoles());
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "User registered successfully",
                "roles", user.getRoles() // Return assigned roles
        ));
    }

    /*
     * Authenticates a user and generates a JWT token.
     * @param dto DTO containing username and password
     * @return ResponseEntity with JWT token and roles if successful; error otherwise
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO dto) {
        try {
            logger.info("Login attempt for username: {}", dto.getUsername());

            // Authenticate user credentials using Spring Security
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
            );

            // Retrieve user details and roles from database
            User user = userService.findByUsername(dto.getUsername());
            List<String> roles = new ArrayList<>(user.getRoles());

            // Generate JWT token for authenticated user
            String token = jwtTokenProvider.generateToken(user.getUsername(), roles);

            logger.info("User {} logged in successfully with roles: {}", dto.getUsername(), roles);

            // Return token and roles
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "token", token,
                    "roles", roles
            ));

        } catch (BadCredentialsException ex) {
            // Invalid username/password
            logger.warn("Invalid login attempt for username: {}", dto.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "status", "error",
                            "message", "Invalid username or password"
                    ));
        }
    }
}
