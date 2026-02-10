package com.example.smartexpensetracker.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

/*
 * Data Transfer Object (DTO) for creating, updating, or returning an Expense.
 * Includes validation constraints for requests and an ID for responses.
 */
public class ExpenseDTO {

    // ID of the expense (returned in responses)
//    private Long id;

    @NotBlank(message = "Title is required") // Cannot be null or empty
    private String title;

    @NotNull(message = "Amount is required") // Must not be null
    @Positive(message = "Amount must be positive") // Must be greater than 0
    private Double amount;

    @NotBlank(message = "Category is required") // Cannot be null or empty
    private String category;

    @NotNull(message = "Date is required") // Must not be null
    private LocalDate date;

    // Username of the user for whom the expense is created
    // Optional for regular users (set automatically), required if ADMIN specifies
    private String username;

    // Default constructor
    public ExpenseDTO() {}

    // Parameterized constructor
    public ExpenseDTO( String title, Double amount, String category, LocalDate date, String username) {
//        this.id = id;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.username = username;
    }

    // Getters & Setters
//    public Long getId() { return id; }
//    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
