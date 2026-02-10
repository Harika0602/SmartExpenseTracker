package com.example.smartexpensetracker.service;

import com.example.smartexpensetracker.dto.ExpenseDTO;
import com.example.smartexpensetracker.entity.Expense;
import com.example.smartexpensetracker.entity.User;
import com.example.smartexpensetracker.exception.ResourceNotFoundException;
import com.example.smartexpensetracker.repository.ExpenseRepository;
import com.example.smartexpensetracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CacheManager cacheManager;

    @InjectMocks
    private ExpenseService expenseService;

    @Mock
    private UserDetails userDetails;

    private User user;
    private ExpenseDTO dto;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("harika");
        user.setRoles(Set.of("ROLE_USER"));

        dto = new ExpenseDTO();
        dto.setTitle("Lunch");
        dto.setAmount(100.0);
        dto.setCategory("Food");
        dto.setDate(LocalDate.now());
    }


    @Test
    void testAddExpense_AsNormalUser_Success() {
        // Arrange
        when(userDetails.getUsername()).thenReturn("harika");

        // Use raw Collection to avoid generic issues
        GrantedAuthority authority = () -> "ROLE_USER";
        Collection authorities = List.of(authority);
        when(userDetails.getAuthorities()).thenReturn(authorities);

        when(userRepository.findByUsername("harika")).thenReturn(Optional.of(user));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Expense result = expenseService.addExpense(dto, userDetails);

        // Assert
        assertEquals("harika", result.getUser().getUsername());
        assertEquals("Lunch", result.getTitle());
        verify(expenseRepository, times(1)).save(any(Expense.class));
    }

    @Test
    void testAddExpense_UserNotFound_ThrowsException() {
        // Arrange
        when(userDetails.getUsername()).thenReturn("unknown");
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            expenseService.addExpense(dto, userDetails);
        });

        verify(expenseRepository, never()).save(any());
    }

    @Test
    void testAddExpense_AsAdmin_AddsForAnotherUser() {
        // Arrange
        dto.setUsername("john"); // admin adding for someone else
        User john = new User();
        john.setId(2L);
        john.setUsername("john");
        john.setRoles(Set.of("ROLE_USER"));

        when(userDetails.getUsername()).thenReturn("admin");

        GrantedAuthority adminAuthority = () -> "ROLE_ADMIN"; // give admin role
        Collection authorities = List.of(adminAuthority);
        when(userDetails.getAuthorities()).thenReturn(authorities);

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(john));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Expense result = expenseService.addExpense(dto, userDetails);

        // Assert
        assertEquals("john", result.getUser().getUsername());
        assertEquals("Lunch", result.getTitle());
        verify(expenseRepository, times(1)).save(any(Expense.class));
    }


}
