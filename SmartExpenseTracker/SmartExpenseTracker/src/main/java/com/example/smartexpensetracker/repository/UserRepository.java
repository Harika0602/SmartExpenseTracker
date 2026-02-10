package com.example.smartexpensetracker.repository;

import com.example.smartexpensetracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/*
 * Repository interface for User entity.
 * Extends JpaRepository to provide standard CRUD operations.
 * Includes custom query methods for user-specific checks and lookups.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /*
     * Find a user by their username.
     * @param username The username to search for
     * @return Optional containing the User if found, empty otherwise
     */
    Optional<User> findByUsername(String username);

    /*
     * Check if a username already exists in the database.
     * @param username The username to check
     * @return true if the username exists, false otherwise
     */
    boolean existsByUsername(String username);
    List<User> findAllByUsernameIn(List<String> usernames);
}
