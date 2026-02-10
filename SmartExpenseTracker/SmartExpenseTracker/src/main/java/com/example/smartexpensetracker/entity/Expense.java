package com.example.smartexpensetracker.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.time.LocalDate;

/*
 * Entity representing an Expense.
 * Stores information about a single expense entry, including:
 * - title, amount, category, date
 * - associated user
 * Supports JPA auditing for tracking creation and modification metadata.
 */
@Entity
@Table(name = "expenses")
@EntityListeners(AuditingEntityListener.class) // Enable JPA auditing for this entity
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Primary key

    private String title; // Expense title/description
    private Double amount; // Amount spent
    private String category; // Expense category (e.g., Food, Travel)
    private LocalDate date; // Date of the expense

    @ManyToOne
    @JoinColumn(name = "user_id") // Foreign key to User entity
    private User user; // Owner of the expense

    //JPA Auditing Fields
    @CreatedBy
    @Column(updatable = false)
    private String createdBy; // User who created the record

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdDate; // Timestamp when record was created

    @LastModifiedBy
    private String modifiedBy; // User who last modified the record

    @LastModifiedDate
    private LocalDateTime modifiedDate; // Timestamp when record was last modified

    /*
     * Default no-args constructor required by JPA.
     */
    public Expense() {}

    /*
     * Constructor for creating a new Expense instance.
     * @param title Expense title
     * @param amount Expense amount
     * @param category Expense category
     * @param date Date of expense
     * @param user Owner of the expense
     */
    public Expense(String title, Double amount, String category, LocalDate date, User user) {
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.user = user;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    public String getModifiedBy() { return modifiedBy; }
    public void setModifiedBy(String modifiedBy) { this.modifiedBy = modifiedBy; }

    public LocalDateTime getModifiedDate() { return modifiedDate; }
    public void setModifiedDate(LocalDateTime modifiedDate) { this.modifiedDate = modifiedDate; }
}
