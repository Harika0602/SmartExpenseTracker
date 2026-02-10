package com.example.smartexpensetracker.service;

import com.example.smartexpensetracker.entity.User;
import com.example.smartexpensetracker.exception.ResourceNotFoundException;
import com.example.smartexpensetracker.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

/*
 * Service layer for managing User entities.
 * Responsibilities:
 * 1. Register new users with proper roles and password encoding.
 * 2. Fetch users by username or fetch all users.
 * 3. Delete users and handle cache eviction.
 * 4. Provide logging for auditing purposes.
 * 5. Supports caching to improve performance for frequent queries.
 */
@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CacheManager cacheManager;

    /*
     * Registers a new user with a role and encoded password.
     * Default role is ROLE_USER if none provided.
     * Evicts caches for username and all users after registration.
     * @param username Username of the new user
     * @param password Plain-text password to encode
     * @param role Role of the user ("USER" or "ADMIN")
     * @return Saved User entity
     * @throws IllegalArgumentException if role is invalid
     */
    @Transactional
    public User registerUser(String username, String password, String role) {
        if (userRepository.existsByUsername(username)) {
            logger.warn("Registration failed. Username {} already exists", username);
            return null;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));

        HashSet<String> roles = new HashSet<>();
        if (role == null || role.isEmpty()) {
            roles.add("ROLE_USER");
            logger.info("Registering user {} with default role ROLE_USER", username);
        } else if (role.equalsIgnoreCase("ADMIN") || role.equalsIgnoreCase("USER")) {
            roles.add("ROLE_" + role.toUpperCase());
            logger.info("Registering user {} with role ROLE_{}", username, role.toUpperCase());
        } else {
            logger.error("Invalid role {} for username {}", role, username);
            throw new IllegalArgumentException("Invalid role: " + role);
        }
        user.setRoles(roles);

        User savedUser = userRepository.save(user);
        logger.info("User {} registered successfully with ID {}", username, savedUser.getId());

        // Evict caches to maintain consistency
        cacheManager.getCache("usersByUsername").evict(username);
        cacheManager.getCache("allUsers").clear();

        return savedUser;
    }

    /*
     * Fetch a user by their username.
     * Uses caching to improve performance for frequently queried users.
     * @param username Username to fetch
     * @return User entity
     * @throws ResourceNotFoundException if user does not exist
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "usersByUsername", key = "#username")
    public User findByUsername(String username) {
        logger.info("Fetching user {} from DB", username);
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    /*
     * Fetch all users in the system.
     * Uses caching for performance optimization.
     * @return List of all User entities
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "allUsers")
    public List<User> getAllUsers() {
        logger.info("Fetching all users from DB");
        return userRepository.findAll();
    }

    /*
     * Deletes a user by username.
     * Evicts caches for username and all users to maintain consistency.
     * @param username Username of the user to delete
     * @throws ResourceNotFoundException if user does not exist
     */
    @Transactional
    public void deleteUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        userRepository.delete(user);

        // Evict caches
        cacheManager.getCache("usersByUsername").evict(username);
        cacheManager.getCache("allUsers").clear();

        logger.info("Deleted user {} with ID {}", username, user.getId());
    }
}
