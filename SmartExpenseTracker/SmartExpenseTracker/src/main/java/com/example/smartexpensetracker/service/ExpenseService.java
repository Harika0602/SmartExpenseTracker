package com.example.smartexpensetracker.service;

import com.example.smartexpensetracker.dto.ExpenseDTO;
import com.example.smartexpensetracker.entity.Expense;
import com.example.smartexpensetracker.entity.User;
import com.example.smartexpensetracker.exception.ResourceNotFoundException;
import com.example.smartexpensetracker.repository.ExpenseRepository;
import com.example.smartexpensetracker.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    private static final Logger logger = LoggerFactory.getLogger(ExpenseService.class);

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CacheManager cacheManager;

    // ------------------- ADD SINGLE EXPENSE -------------------
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "expensesByUser", allEntries = true),
            @CacheEvict(value = "expensesById", allEntries = true),
            @CacheEvict(value = "expensesPaginated", allEntries = true)
    })
    public Expense addExpense(ExpenseDTO dto, UserDetails userDetails) {
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!isAdmin) dto.setUsername(currentUser.getUsername());

        User expenseUser = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + dto.getUsername()));

        Expense expense = new Expense(dto.getTitle(), dto.getAmount(), dto.getCategory(), dto.getDate(), expenseUser);
        Expense saved = expenseRepository.save(expense);

        logger.info("Added expense ID {} for user {}", saved.getId(), saved.getUser().getUsername());
        logCacheStats("expensesById");
        logCacheStats("expensesByUser");
        logCacheStats("expensesPaginated");
        return saved;
    }

    // ------------------- ADD BATCH EXPENSES -------------------
    @Transactional
    public List<Expense> addBatchExpenses(List<ExpenseDTO> dtos, UserDetails userDetails) {
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<String> usernames = dtos.stream()
                .map(dto -> {
                    if (!isAdmin) dto.setUsername(currentUser.getUsername());
                    return dto.getUsername();
                })
                .distinct()
                .toList();

        Map<String, User> usersMap = userRepository.findAllByUsernameIn(usernames)
                .stream()
                .collect(Collectors.toMap(User::getUsername, u -> u));

        List<Expense> expenses = dtos.stream()
                .map(dto -> {
                    User expenseUser = usersMap.get(dto.getUsername());
                    if (expenseUser == null)
                        throw new ResourceNotFoundException("User not found: " + dto.getUsername());
                    return new Expense(dto.getTitle(), dto.getAmount(), dto.getCategory(), dto.getDate(), expenseUser);
                })
                .toList();

        List<Expense> savedExpenses = expenseRepository.saveAll(expenses);
        cacheManager.getCache("expensesByUser").clear();
        cacheManager.getCache("expensesPaginated").clear();

        logger.info("Batch added {} expenses", savedExpenses.size());
        logCacheStats("expensesByUser");
        logCacheStats("expensesPaginated");
        return savedExpenses;
    }

    // ------------------- UPDATE EXPENSE -------------------
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "expensesById", key = "#id"),
            @CacheEvict(value = "expensesByUser", allEntries = true),
            @CacheEvict(value = "expensesPaginated", allEntries = true)
    })
    public Expense updateExpense(Long id, ExpenseDTO dto, UserDetails userDetails) {
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        Expense existingExpense = getExpenseById(id);

        if (!isAdmin && !existingExpense.getUser().getUsername().equals(userDetails.getUsername())) {
            throw new ResourceNotFoundException("You cannot update this expense");
        }

        String targetUsername = isAdmin
                ? (dto.getUsername() != null ? dto.getUsername() : existingExpense.getUser().getUsername())
                : userDetails.getUsername();

        User expenseUser = userRepository.findByUsername(targetUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + targetUsername));

        existingExpense.setTitle(dto.getTitle());
        existingExpense.setAmount(dto.getAmount());
        existingExpense.setCategory(dto.getCategory());
        existingExpense.setDate(dto.getDate());
        existingExpense.setUser(expenseUser);

        Expense updated = expenseRepository.save(existingExpense);

        logger.info("Updated expense ID {} for user {}", updated.getId(), updated.getUser().getUsername());
        logCacheStats("expensesById");
        logCacheStats("expensesByUser");
        logCacheStats("expensesPaginated");
        return updated;
    }

    // ------------------- DELETE EXPENSE -------------------
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "expensesById", key = "#id"),
            @CacheEvict(value = "expensesByUser", allEntries = true),
            @CacheEvict(value = "expensesPaginated", allEntries = true)
    })
    public void deleteExpense(Long id) {
        Expense expense = getExpenseById(id);
        expenseRepository.delete(expense);
        logger.info("Deleted expense ID {} for user {}", expense.getId(), expense.getUser().getUsername());
        logCacheStats("expensesById");
        logCacheStats("expensesByUser");
        logCacheStats("expensesPaginated");
    }

    // ------------------- FETCH METHODS -------------------
    @Transactional(readOnly = true)
    @Cacheable(value = "expensesById", key = "#id")
    public Expense getExpenseById(Long id) {
        logCacheHitOrMiss("expensesById", id);
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "expensesByUser", key = "#username")
    public List<Expense> getExpensesByUser(String username) {
        logCacheHitOrMiss("expensesByUser", username);
        return expenseRepository.findByUser_Username(username);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "expensesPaginated", key = "#username + '-' + #page + '-' + #size + '-' + #isAdmin")
    public Page<Expense> getExpensesPaginated(String username, int page, int size, boolean isAdmin) {
        String key = username + "-" + page + "-" + size + "-" + isAdmin;
        logCacheHitOrMiss("expensesPaginated", key);
        PageRequest pageRequest = PageRequest.of(page, size);

        if (isAdmin && username != null && !username.isEmpty()) {
            return expenseRepository.findByUser_Username(username, pageRequest);
        } else if (isAdmin) {
            return expenseRepository.findAll(pageRequest);
        } else {
            return expenseRepository.findByUser_Username(username, pageRequest);
        }
    }

    @Transactional(readOnly = true)
    public List<Expense> getAllExpenses() {
        logger.info("Fetching all expenses for admin");
        return expenseRepository.findAll();
    }

    // ------------------- AUDIT LOG -------------------
    @Transactional(readOnly = true)
    @Cacheable(value = "auditLogs", key = "#page + '-' + #size + '-' + #username + '-' + #category")
    public Page<Expense> getAuditLogPaginated(int page, int size, String username, String category) {
        String key = page + "-" + size + "-" + username + "-" + category;
        logCacheHitOrMiss("auditLogs", key);

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());

        if (username != null && !username.isEmpty() && category != null && !category.isEmpty()) {
            return expenseRepository.findByUser_UsernameAndCategoryContainingIgnoreCase(username, category, pageable);
        } else if (username != null && !username.isEmpty()) {
            return expenseRepository.findByUser_Username(username, pageable);
        } else if (category != null && !category.isEmpty()) {
            return expenseRepository.findByCategoryContainingIgnoreCase(category, pageable);
        } else {
            return expenseRepository.findAll(pageable);
        }
    }

    // ------------------- CACHE LOGGING -------------------
    public void logCacheStats(String cacheName) {
        var cache = cacheManager.getCache(cacheName);
        if (cache != null && cache.getNativeCache() instanceof com.github.benmanes.caffeine.cache.Cache<?, ?> nativeCache) {
            var stats = nativeCache.stats();
            logger.info("Cache Stats [{}] - hits: {}, misses: {}, evictions: {}, loadCount: {}",
                    cacheName, stats.hitCount(), stats.missCount(), stats.evictionCount(), stats.loadCount());
        } else {
            logger.warn("Cache not found or not a Caffeine cache: {}", cacheName);
        }
    }

    private void logCacheHitOrMiss(String cacheName, Object key) {
        if (cacheManager.getCache(cacheName).get(key) != null)
            logger.info("Cache HIT [{}] for key {}", cacheName, key);
        else
            logger.info("Cache MISS [{}] for key {}", cacheName, key);
    }
}
