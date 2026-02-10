package com.example.smartexpensetracker.controller;

import com.example.smartexpensetracker.dto.ExpenseDTO;
import com.example.smartexpensetracker.entity.Expense;
import com.example.smartexpensetracker.service.ExpenseService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * Controller responsible for handling REST API endpoints related to expenses.
 * Delegates business logic to ExpenseService.
 */
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping("/single")
    public Expense addExpense(@Valid @RequestBody ExpenseDTO dto,
                              @AuthenticationPrincipal UserDetails userDetails) {
        return expenseService.addExpense(dto, userDetails);
    }

    @PostMapping("/batch")
    public List<Expense> addBatchExpenses(@Valid @RequestBody List<ExpenseDTO> dtos,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        return expenseService.addBatchExpenses(dtos, userDetails);
    }

    @PutMapping("/{id}")
    public Expense updateExpense(@PathVariable Long id,
                                 @Valid @RequestBody ExpenseDTO dto,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        return expenseService.updateExpense(id, dto, userDetails);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public String deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return "Deleted successfully";
    }

    @GetMapping("/{id}")
    public Expense getExpenseById(@PathVariable Long id,
                                  @AuthenticationPrincipal UserDetails userDetails) {
        return expenseService.getExpenseById(id);
    }

    @GetMapping("/all")
    public List<Expense> getAllExpenses(@AuthenticationPrincipal UserDetails userDetails,
                                        @RequestParam(required = false) String username) {
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin)
            return expenseService.getExpensesByUser(userDetails.getUsername());
        else if (username != null && !username.isEmpty())
            return expenseService.getExpensesByUser(username);
        else
            return expenseService.getAllExpenses();
    }

    @GetMapping
    public Map<String, Object> getExpenses(@AuthenticationPrincipal UserDetails userDetails,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int size,
                                           @RequestParam(required = false) String username) {

        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        String effectiveUsername = isAdmin ? username : userDetails.getUsername();

        Page<Expense> expensesPage = expenseService.getExpensesPaginated(effectiveUsername, page, size, isAdmin);

        return Map.of(
                "content", expensesPage.getContent(),
                "totalPages", expensesPage.getTotalPages(),
                "currentPage", expensesPage.getNumber(),
                "totalElements", expensesPage.getTotalElements()
        );
    }

    @GetMapping("/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> getAuditLog(@RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int size,
                                           @RequestParam(required = false) String username,
                                           @RequestParam(required = false) String category) {

        Page<Expense> expensesPage = expenseService.getAuditLogPaginated(page, size, username, category);

        return Map.of(
                "content", expensesPage.getContent(),
                "totalPages", expensesPage.getTotalPages(),
                "currentPage", expensesPage.getNumber(),
                "totalElements", expensesPage.getTotalElements()
        );
    }
}
