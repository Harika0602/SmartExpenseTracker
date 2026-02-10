# Smart Expense Tracker

## Overview
Smart Expense Tracker is a secure, role-based expense management system built with Spring Boot, Spring Security (JWT), JPA/Hibernate, Caffeine caching, and MySQL.  
It allows users to register, log in, and manage personal expenses, while administrators can manage all users and audit activities.

## Features

### Authentication & Authorization
- JWT-based Authentication for stateless security.
- Role-based access control:
    - ROLE_USER: Manage personal expenses.
    - ROLE_ADMIN: Manage all users and expenses, access audit logs.
- Password encryption using BCrypt.
- User registration with default or custom roles.

### Expense Management
- CRUD operations for expenses.
- Single and batch expense addition.
- Pagination support for listing expenses.
- Audit logging with JPA auditing (createdBy, createdDate, modifiedBy, modifiedDate).

### Caching
- Integrated Caffeine Cache to improve performance:
    - usersByUsername, allUsers
    - expensesById, expensesByUser, expensesPaginated
- Automatic cache eviction on create/update/delete operations.

### Security
- JWT authentication filter for request validation.
- Custom UserDetailsService to load users for authentication.
- Configurable CORS for frontend integration.
- All endpoints secured by default, except authentication endpoints.

## Technology Stack
- Backend: Spring Boot, Spring Security, Spring Data JPA, Hibernate
- Database: MySQL 
- Caching: Caffeine
- Security: JWT, BCryptPasswordEncoder
- Build Tool: Maven
- Frontend: React integration

## Project Structure

src/main/java/com/example/smartexpensetracker
│
├── config
│ ├── SecurityConfig.java # Security configuration (JWT, CORS)
│ ├── AuditConfig.java # JPA auditing configuration
│ └── CacheConfig.java # Caffeine cache configuration
│
├── controller
│ ├── AuthController.java # Registration and login endpoints
│ └── ExpenseController.java # CRUD endpoints for expenses
│
├── entity
│ ├── User.java # User entity with roles
│ └── Expense.java # Expense entity with auditing
│
├── repository
│ ├── UserRepository.java # JPA repository for User
│ └── ExpenseRepository.java # JPA repository for Expense
│
├── service
│ ├── UserService.java # Business logic for User management
│ └── ExpenseService.java # Business logic for Expense management
│
└── security
├── JwtTokenProvider.java # Generates and validates JWTs
├── JwtAuthenticationFilter.java # JWT request filter
└── CustomUserDetailsService.java # Loads user details for auth

### API Endpoints
## Authentication

POST /api/auth/register
Register a new user. Requires username, password, and optional role.

POST /api/auth/login
Login a user. Requires username and password. Returns JWT token and roles.

## Expenses

POST /api/expenses/single
Add a single expense. Accepts ExpenseDTO in request body.

POST /api/expenses/batch
Add multiple expenses in batch. Accepts a list of ExpenseDTO.

PUT /api/expenses/{id}
Update an existing expense by ID. Requires ExpenseDTO.

DELETE /api/expenses/{id}
Delete an expense by ID. Admin only.

GET /api/expenses
Get paginated expenses. Supports page, size, and optional username for admins.

GET /api/expenses/{id}
Get a single expense by ID. Access restricted based on role.

GET /api/expenses/all
Get all expenses. Admins can filter by username.

GET /api/expenses/audit
Get all expenses for audit purposes. Admin only.

## Users

GET /api/users
Get all users.

GET /api/users/{username}
Get user details by username.

DELETE /api/users/{username}
Delete a user by username.

## Key Implementations 
- Secure password handling with BCrypt.
- JWT for stateless authentication.
- Caffeine caching for improved performance.
- Role-based access using Spring Security annotations.
- JPA Auditing tracks user actions automatically.
- Batch operations for efficiency.
- SLF4J logging for critical actions.
- Exception handling for invalid requests or unauthorized access.



