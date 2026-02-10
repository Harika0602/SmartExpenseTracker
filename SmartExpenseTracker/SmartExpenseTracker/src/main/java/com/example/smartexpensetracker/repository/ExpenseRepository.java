package com.example.smartexpensetracker.repository;

import com.example.smartexpensetracker.entity.Expense;
import com.example.smartexpensetracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/*
 * Repository interface for Expense entity.
 * Extends JpaRepository to provide standard CRUD operations.
 * Includes custom query methods for retrieving expenses by user.
 */
@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    /*
     * Find all expenses belonging to a specific user.
     * @param user The User entity
     * @return List of Expense objects for the given user
     */
    List<Expense> findByUser(User user);

    List<Expense> findByUser_Username(String username);

    /*
     * Find expenses for a given username with pagination support.
     * @param username The username of the user
     * @param pageable Pageable object containing page number, size, and sorting info
     * @return Page of Expense objects for the given username
     */
    Page<Expense> findByUser_Username(String username, Pageable pageable);

    Page<Expense> findByCategoryContainingIgnoreCase(String category, Pageable pageable);

    Page<Expense> findByUser_UsernameAndCategoryContainingIgnoreCase(String username, String category, Pageable pageable);
}
