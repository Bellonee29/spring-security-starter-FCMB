# Spring Security Starter - Production-Ready Authentication & Authorization

## 📋 Overview

This project demonstrates **a reusable Spring Boot Starter** for authentication and authorization. It follows enterprise-level design patterns, clean architecture principles, and Spring Boot best practices.

### Architecture Components

```
┌─────────────────────────────────────────────────────────┐
│              Sample Application                         │
│  (Business Logic - Consumes the Starter)               │
│  ┌──────────────────────────────────────────────┐      │
│  │ Controllers (Public, User, Admin)            │      │
│  │ Services (Auth, User)                        │      │
│  │ Repositories (User, Role)                    │      │
│  │ Entities (User, Role)                        │      │
│  │ UserDetailsService Implementation            │      │
│  └──────────────────────────────────────────────┘      │
└─────────────────────────────────────────────────────────┘
                        ↓ depends on
┌─────────────────────────────────────────────────────────┐
│           Core Security Starter Library                 │
│  (Reusable - Cross-Cutting Security Concerns)          │
│  ┌──────────────────────────────────────────────┐      │
│  │ Auto-Configuration                           │      │
│  │ JWT Token Provider                           │      │
│  │ JWT Authentication Filter                    │      │
│  │ Security Configuration                       │      │
│  │ Global Exception Handler                     │      │
│  │ Audit Logging                                │      │
│  │ Error Response Models                        │      │
│  │ Configuration Properties                     │      │
│  └──────────────────────────────────────────────┘      │
└─────────────────────────────────────────────────────────┘
```

---

## 🎯 Key Features

### Core Security Starter

✅ **JWT Authentication**
- HMAC-SHA512 signed tokens
- Configurable secret key and expiration
- Token validation in filter chain
- User claims (userId, username, roles)

✅ **Role-Based Authorization**
- Method-level security (`@PreAuthorize`)
- URL-level access control
- Flexible role hierarchy

✅ **Cross-Cutting Concerns (In Starter)**
- JWT filter and utilities
- Global exception handling (401, 403)
- Standardized error responses
- Security audit logging
- Request timing and monitoring

✅ **Production-Ready**
- BCrypt password hashing
- CORS configuration
- Stateless session management
- Comprehensive logging
- Thread-safe implementation

✅ **Spring Boot Auto-Configuration**
- Zero configuration in consumer apps
- Externalized configuration via `application.yml`
- Override any component if needed

---

## 🏗️ Project Structure

```
spring-security-starter/
│
├── core-security-starter/              # Reusable Library
│   ├── src/main/java/com/security/core/
│   │   ├── autoconfigure/
│   │   │   └── CoreSecurityAutoConfiguration.java    # Auto-config
│   │   ├── config/
│   │   │   └── CoreSecurityConfiguration.java        # Security config
│   │   ├── filter/
│   │   │   └── JwtAuthenticationFilter.java          # JWT filter
│   │   ├── jwt/
│   │   │   └── JwtTokenProvider.java                 # JWT utilities
│   │   ├── exception/
│   │   │   └── GlobalSecurityExceptionHandler.java   # Exception handling
│   │   ├── audit/
│   │   │   ├── SecurityAuditLogger.java              # Audit logging
│   │   │   └── SecurityAuditInterceptor.java         # Request interceptor
│   │   ├── properties/
│   │   │   └── SecurityProperties.java               # Config properties
│   │   └── model/
│   │       ├── ErrorResponse.java                    # Error model
│   │       └── AuthenticationResponse.java           # Auth response
│   └── src/main/resources/
│       └── META-INF/
│           └── spring.factories                      # Auto-config registration
│
└── sample-application/                 # Consumer Application
    ├── src/main/java/com/sample/app/
    │   ├── controller/
    │   │   ├── AuthController.java                   # Login endpoint
    │   │   ├── PublicController.java                 # Public health
    │   │   ├── UserController.java                   # User /me
    │   │   └── AdminController.java                  # Admin /users
    │   ├── service/
    │   │   ├── AuthService.java                      # Auth logic
    │   │   └── UserService.java                      # User logic
    │   ├── security/
    │   │   └── CustomUserDetailsService.java         # UserDetails impl
    │   ├── repository/
    │   │   ├── UserRepository.java                   # User data access
    │   │   └── RoleRepository.java                   # Role data access
    │   ├── entity/
    │   │   ├── User.java                             # User entity
    │   │   └── Role.java                             # Role entity
    │   ├── dto/
    │   │   └── LoginRequest.java                     # Login DTO
    │   ├── DataInitializer.java                      # Demo data
    │   └── SampleApplication.java                    # Main class
    └── src/main/resources/
        └── application.yml                           # App configuration
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- IDE (IntelliJ IDEA, Eclipse, VS Code)

### Build the Project

```bash
# Clone or navigate to project directory
cd spring-security-starter

# Build all modules
mvn clean install

# Run the sample application
cd sample-application
mvn spring-boot:run
```

The application will start on `http://localhost:8080` 
The Swagger documentation start on 'http://localhost:8080/swagger-ui/index.html#'


### Demo Credentials

```
Admin User:
- Username: admin
- Password: admin123
- Roles: ROLE_ADMIN

Regular User:
- Username: user
- Password: user123
- Roles: ROLE_USER
```

---

## 🔐 API Endpoints

### Public Endpoints (No Authentication Required)

#### 1. Health Check
**Endpoint:** `GET /api/public/health`

**Description:** Public endpoint for service health monitoring

**Request:**
```bash
curl -X GET http://localhost:8080/api/public/health
```

**Response:**
```json
{
  "status": "UP",
  "timestamp": "2024-02-11T03:40:00Z",
  "service": "sample-security-application",
  "version": "1.0.0"
}
```

---

#### 2. Login
**Endpoint:** `POST /api/auth/login`

**Description:** Authenticate user and receive JWT token

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "usernameOrEmail": "admin",
    "password": "admin123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "userId": "123",
  "username": "admin",
  "email": "admin@example.com",
  "roles": ["ROLE_ADMIN"],
  "expiresAt": "2024-02-11T04:40:00Z",
  "issuedAt": "2024-02-11T03:40:00Z"
}
```

---

### User Endpoints (Requires Authentication)

#### 3. Get Current User
**Endpoint:** `GET /api/user/me`

**Description:** Get information about the currently authenticated user

**Request:**
```bash
curl -X GET http://localhost:8080/api/user/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Response:**
```json
{
  "success": true,
  "message": "Current user retrieved",
  "data": {
    "id": "123",
    "username": "admin",
    "email": "admin@example.com",
    "roles": ["ROLE_ADMIN"],
    "enabled": true,
    "accountNonLocked": true,
    "createdAt": "2024-02-11T03:40:00",
    "updatedAt": "2024-02-11T03:40:00"
  },
  "timestamp": "2024-02-11T03:40:00Z"
}
```

**Error (No Token):**
```json
{
  "status": 401,
  "errorCode": "UNAUTHORIZED",
  "message": "Authentication required"
}
```

---

#### 4. Update Profile
**Endpoint:** `PUT /api/user/profile`

**Description:** Update current user's profile information

**Request:**
```bash
curl -X PUT http://localhost:8080/api/user/profile \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newusername",
    "email": "newemail@example.com"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Profile updated successfully",
  "data": {
    "id": "123",
    "username": "newusername",
    "email": "newemail@example.com",
    "roles": ["ROLE_USER"],
    "enabled": true,
    "accountNonLocked": true
  },
  "timestamp": "2024-02-11T03:40:00Z"
}
```

---

#### 5. Change Password
**Endpoint:** `POST /api/user/change-password`

**Description:** Change current user's password

**Request:**
```bash
curl -X POST http://localhost:8080/api/user/change-password \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "currentPassword": "user123",
    "newPassword": "newPassword456"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Password changed successfully",
  "data": null,
  "timestamp": "2024-02-11T03:40:00Z"
}
```

---

### Admin Endpoints (Requires ROLE_ADMIN)

#### 6. Get All Users (Paginated)
**Endpoint:** `GET /api/admin/users`

**Description:** Get list of all users with pagination

**Request:**
```bash
curl -X GET "http://localhost:8080/api/admin/users?page=0&size=10&sortBy=username&direction=asc" \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

**Response:**
```json
{
  "success": true,
  "message": "Users retrieved successfully",
  "data": {
    "content": [
      {
        "id": "1",
        "username": "admin",
        "email": "admin@example.com",
        "roles": ["ROLE_ADMIN"],
        "enabled": true,
        "accountNonLocked": true,
        "createdAt": "2024-02-11T03:40:00",
        "updatedAt": "2024-02-11T03:40:00"
      },
      {
        "id": "2",
        "username": "user",
        "email": "user@example.com",
        "roles": ["ROLE_USER"],
        "enabled": true,
        "accountNonLocked": true,
        "createdAt": "2024-02-11T03:40:00",
        "updatedAt": "2024-02-11T03:40:00"
      }
    ],
    "totalElements": 2,
    "totalPages": 1,
    "size": 10,
    "number": 0
  },
  "timestamp": "2024-02-11T03:40:00Z"
}
```

**Error (Non-Admin User):**
```json
{
  "status": 403,
  "errorCode": "ACCESS_DENIED",
  "message": "You don't have permission to access this resource",
  "path": "/api/admin/users",
  "traceId": "abc123-def456-ghi789"
}
```

---

#### 7. Get All Users (Non-Paginated)
**Endpoint:** `GET /api/admin/users/all`

**Description:** Get complete list of all users

**Request:**
```bash
curl -X GET http://localhost:8080/api/admin/users/all \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

**Response:**
```json
{
  "success": true,
  "message": "Retrieved 2 users",
  "data": [
    {
      "id": "1",
      "username": "admin",
      "email": "admin@example.com",
      "roles": ["ROLE_ADMIN"],
      "enabled": true,
      "accountNonLocked": true
    },
    {
      "id": "2",
      "username": "user",
      "email": "user@example.com",
      "roles": ["ROLE_USER"],
      "enabled": true,
      "accountNonLocked": true
    }
  ],
  "timestamp": "2024-02-11T03:40:00Z"
}
```

---

#### 8. Get User by ID
**Endpoint:** `GET /api/admin/users/{id}`

**Description:** Get specific user details by ID

**Request:**
```bash
curl -X GET http://localhost:8080/api/admin/users/123 \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

**Response:**
```json
{
  "success": true,
  "message": "User retrieved successfully",
  "data": {
    "id": "123",
    "username": "admin",
    "email": "admin@example.com",
    "roles": ["ROLE_ADMIN"],
    "enabled": true,
    "accountNonLocked": true,
    "createdAt": "2024-02-11T03:40:00",
    "updatedAt": "2024-02-11T03:40:00"
  },
  "timestamp": "2024-02-11T03:40:00Z"
}
```

---

#### 9. Create New User
**Endpoint:** `POST /api/admin/users`

**Description:** Create a new user (admin only)

**Request:**
```bash
curl -X POST http://localhost:8080/api/admin/users \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newuser",
    "email": "newuser@example.com",
    "password": "password123",
    "roleNames": ["ROLE_USER"]
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "User created successfully",
  "data": {
    "id": "456",
    "username": "newuser",
    "email": "newuser@example.com",
    "roles": ["ROLE_USER"],
    "enabled": true,
    "accountNonLocked": true,
    "createdAt": "2024-02-11T03:40:00",
    "updatedAt": "2024-02-11T03:40:00"
  },
  "timestamp": "2024-02-11T03:40:00Z"
}
```

---

#### 10. Update User
**Endpoint:** `PUT /api/admin/users/{id}`

**Description:** Update user information (admin only)

**Request:**
```bash
curl -X PUT http://localhost:8080/api/admin/users/456 \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "updateduser",
    "email": "updated@example.com"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "User updated successfully",
  "data": {
    "id": "456",
    "username": "updateduser",
    "email": "updated@example.com",
    "roles": ["ROLE_USER"],
    "enabled": true,
    "accountNonLocked": true
  },
  "timestamp": "2024-02-11T03:40:00Z"
}
```

---

#### 11. Delete User
**Endpoint:** `DELETE /api/admin/users/{id}`

**Description:** Delete a user (admin only)

**Request:**
```bash
curl -X DELETE http://localhost:8080/api/admin/users/456 \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

**Response:**
```json
{
  "success": true,
  "message": "User deleted successfully",
  "data": null,
  "timestamp": "2024-02-11T03:40:00Z"
}
```

---

#### 12. Enable User
**Endpoint:** `PUT /api/admin/users/{id}/enable`

**Description:** Enable a user account (admin only)

**Request:**
```bash
curl -X PUT http://localhost:8080/api/admin/users/456/enable \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

**Response:**
```json
{
  "success": true,
  "message": "User enabled successfully",
  "data": {
    "id": "456",
    "username": "user",
    "email": "user@example.com",
    "enabled": true
  },
  "timestamp": "2024-02-11T03:40:00Z"
}
```

---

#### 13. Disable User
**Endpoint:** `PUT /api/admin/users/{id}/disable`

**Description:** Disable a user account (admin only)

**Request:**
```bash
curl -X PUT http://localhost:8080/api/admin/users/456/disable \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

**Response:**
```json
{
  "success": true,
  "message": "User disabled successfully",
  "data": {
    "id": "456",
    "username": "user",
    "email": "user@example.com",
    "enabled": false
  },
  "timestamp": "2024-02-11T03:40:00Z"
}
```

---

#### 14. Lock User Account
**Endpoint:** `PUT /api/admin/users/{id}/lock`

**Description:** Lock a user account (admin only)

**Request:**
```bash
curl -X PUT http://localhost:8080/api/admin/users/456/lock \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

**Response:**
```json
{
  "success": true,
  "message": "User locked successfully",
  "data": {
    "id": "456",
    "username": "user",
    "email": "user@example.com",
    "accountNonLocked": false
  },
  "timestamp": "2024-02-11T03:40:00Z"
}
```

---

#### 15. Unlock User Account
**Endpoint:** `PUT /api/admin/users/{id}/unlock`

**Description:** Unlock a user account (admin only)

**Request:**
```bash
curl -X PUT http://localhost:8080/api/admin/users/456/unlock \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

**Response:**
```json
{
  "success": true,
  "message": "User unlocked successfully",
  "data": {
    "id": "456",
    "username": "user",
    "email": "user@example.com",
    "accountNonLocked": true
  },
  "timestamp": "2024-02-11T03:40:00Z"
}
```

---

#### 16. Get System Statistics
**Endpoint:** `GET /api/admin/stats`

**Description:** Get system statistics and user counts (admin only)

**Request:**
```bash
curl -X GET http://localhost:8080/api/admin/stats \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

**Response:**
```json
{
  "success": true,
  "message": "Statistics retrieved successfully",
  "data": {
    "totalUsers": 10,
    "enabledUsers": 8,
    "disabledUsers": 2,
    "lockedUsers": 1,
    "adminUsers": 2,
    "regularUsers": 8
  },
  "timestamp": "2024-02-11T03:40:00Z"
}
```


### Configuration Properties Explained

| Property | Description | Default | Required |
|----------|-------------|---------|----------|
| `security.enabled` | Enable/disable security starter | `true` | No |
| `security.jwt.secret` | JWT signing secret (min 256 bits) | - | Yes |
| `security.jwt.expiration-ms` | Token expiration in milliseconds | `3600000` (1 hour) | No |
| `security.jwt.issuer` | JWT issuer claim | `spring-security-starter` | No |
| `security.jwt.audience` | JWT audience claim | `spring-security-starter-api` | No |
| `security.public-endpoints` | List of public endpoints | See config | No |
| `security.enable-audit-logging` | Enable security audit logs | `true` | No |
| `security.expose-detailed-errors` | Show detailed errors | `false` | No |

---

## 🛠️ How It Works

### 1. Auto-Configuration Mechanism

The `core-security-starter` uses Spring Boot's auto-configuration:

```java
// META-INF/spring.factories
org.springframework.boot.autoconfigure.EnableAutoConfiguration=\
com.security.core.autoconfigure.CoreSecurityAutoConfiguration
```

When the starter JAR is on the classpath, Spring Boot automatically:
1. Loads `CoreSecurityAutoConfiguration`
2. Creates all security beans
3. Configures Spring Security
4. Registers JWT filter in filter chain

### 2. JWT Authentication Flow

```
┌──────────┐      ┌────────────────┐      ┌──────────────────┐
│  Client  │─────>│ POST /login    │─────>│  AuthService     │
│          │      │ (Public)       │      │  (Authenticate)  │
└──────────┘      └────────────────┘      └──────────────────┘
                           │                        │
                           │                        ↓
                           │              ┌──────────────────┐
                           │              │ JwtTokenProvider │
                           │<─────────────│ (Generate JWT)   │
                           │              └──────────────────┘
                           ↓
                  ┌─────────────────┐
                  │ Return JWT Token│
                  └─────────────────┘

┌──────────┐      ┌────────────────────┐      ┌───────────────────┐
│  Client  │─────>│ GET /api/user/me   │─────>│ JwtAuthFilter     │
│ + JWT    │      │ (Protected)        │      │ (Extract & Verify)│
└──────────┘      └────────────────────┘      └───────────────────┘
                                                        │
                                                        ↓
                                              ┌──────────────────────┐
                                              │ UserDetailsService   │
                                              │ (Load User)          │
                                              └──────────────────────┘
                                                        │
                                                        ↓
                                              ┌──────────────────────┐
                                              │ SecurityContext      │
                                              │ (Set Authentication) │
                                              └──────────────────────┘
                                                        │
                                                        ↓
                                              ┌──────────────────────┐
                                              │ Controller           │
                                              │ (Process Request)    │
                                              └──────────────────────┘
```

### 3. Request Processing with JWT

1. **Client sends request** with `Authorization: Bearer <token>` header
2. **JwtAuthenticationFilter** intercepts request
3. **Extract JWT** from Authorization header
4. **Validate JWT** signature and expiration
5. **Extract username** from JWT claims
6. **Load UserDetails** from database via UserDetailsService
7. **Create Authentication** object with authorities
8. **Set in SecurityContext** for the request
9. **Continue filter chain** to controller
10. **Controller processes** request with authenticated user

### 4. Authorization Check

```java
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> adminEndpoint() {
    // Spring Security checks:
    // 1. Is user authenticated?
    // 2. Does user have ROLE_ADMIN?
    // 3. If not -> AccessDeniedException -> 403 Forbidden
}
```

---

## 🏛️ Design Patterns Used

### 1. **Auto-Configuration Pattern**
- Spring Boot's convention for starters
- Automatic bean configuration
- Conditional bean creation

### 2. **Strategy Pattern**
- Configurable via `SecurityProperties`
- Different auth/authz strategies
- Pluggable components

### 3. **Chain of Responsibility**
- Spring Security filter chain
- Each filter processes request
- Passes to next filter

### 4. **Template Method Pattern**
- `OncePerRequestFilter` implementation
- `doFilterInternal()` customization
- Common filter logic reused

### 5. **Factory Pattern**
- JWT token creation
- Error response creation
- Bean factories in auto-config

### 6. **Adapter Pattern**
- `CustomUserDetailsService` adapts `User` entity to `UserDetails`
- Integration layer between app and framework

### 7. **Aspect-Oriented Programming (AOP)**
- Global exception handling
- Security audit logging
- Cross-cutting concerns

---

## 🔒 Security Features

### 1. **BCrypt Password Hashing**
```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```
- Adaptive algorithm
- Built-in salt
- Configurable work factor
- Resistant to rainbow tables

### 2. **JWT Security**
- HMAC-SHA512 signature algorithm
- Issuer and audience validation
- Expiration time check
- Configurable secret key

### 3. **Stateless Authentication**
- No server-side sessions
- Horizontally scalable
- Token contains all needed info

### 4. **CORS Configuration**
- Configurable allowed origins
- Supports credentials
- Preflight caching

### 5. **Error Security**
- No sensitive information in errors
- Prevents user enumeration
- Returns 401 instead of 404 for invalid users

### 6. **Audit Logging**
- All authentication attempts logged
- Authorization decisions logged
- IP address and user agent captured
- Trace IDs for correlation

---

## 📊 Exception Handling

All security exceptions are handled globally:

| Exception | HTTP Status | Error Code | Description |
|-----------|-------------|------------|-------------|
| `BadCredentialsException` | 401 | `AUTH_FAILED` | Invalid username/password |
| `DisabledException` | 401 | `AUTH_FAILED` | Account disabled |
| `LockedException` | 401 | `AUTH_FAILED` | Account locked |
| `AccessDeniedException` | 403 | `ACCESS_DENIED` | Insufficient permissions |
| `JwtException` | 401 | `INVALID_TOKEN` | Invalid/expired JWT |
| `UsernameNotFoundException` | 401 | `AUTH_FAILED` | User not found |
| `MethodArgumentNotValidException` | 400 | `VALIDATION_FAILED` | Invalid request data |
| `Exception` | 500 | `INTERNAL_ERROR` | Unexpected error |

### Error Response Format

```json
{
  "status": 401,
  "errorCode": "AUTH_FAILED",
  "message": "Invalid credentials",
  "timestamp": "2024-02-11T03:40:00Z",
  "path": "/api/auth/login",
  "traceId": "abc123-def456-ghi789"
}
```

---

## 🧪 Testing the Application

### Complete Testing Workflow

```bash
# 1. Start the application
mvn spring-boot:run

# 2. Test public endpoint (no auth required)
curl -X GET http://localhost:8080/api/public/health

# 3. Login as admin
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"admin","password":"admin123"}'

# Copy the token from response

# 4. Get current user (requires auth)
curl -X GET http://localhost:8080/api/user/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# 5. Get all users (requires ROLE_ADMIN)
curl -X GET http://localhost:8080/api/admin/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# 6. Test authorization failure - login as regular user
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"user","password":"user123"}'

# Try to access admin endpoint with regular user token
curl -X GET http://localhost:8080/api/admin/users \
  -H "Authorization: Bearer REGULAR_USER_TOKEN"
# Should return 403 Forbidden

# 7. Test authentication failure
curl -X GET http://localhost:8080/api/user/me
# Should return 401 Unauthorized
```

---

## 📝 Best Practices Implemented

### 1. **Separation of Concerns**
- Security logic in starter
- Business logic in application
- Clear module boundaries

### 2. **Dependency Inversion**
- Starter depends on abstractions (UserDetailsService)
- Application provides implementation
- Loose coupling

### 3. **Open/Closed Principle**
- Starter is open for extension
- All beans can be overridden
- Closed for modification

### 4. **Single Responsibility**
- Each class has one purpose
- JWT provider only handles JWT
- Filter only handles authentication

### 5. **DRY (Don't Repeat Yourself)**
- Common security code in starter
- Reusable across multiple applications
- No duplication

### 6. **Configuration Over Code**
- Externalized configuration
- Environment-specific settings
- No hardcoded values

### 7. **Fail-Safe Defaults**
- Security enabled by default
- Secure default configurations
- Explicit opt-out required

---

## 🎯 Interview Talking Points

### Architecture & Design

**Q: Why create a Spring Boot Starter?**
> "A Spring Boot Starter promotes code reuse and consistency. Instead of copying security code across microservices, we create a reusable library. This ensures uniform security implementation, reduces bugs, and simplifies maintenance. The auto-configuration mechanism means zero setup in consumer applications."

**Q: How does auto-configuration work?**
> "Spring Boot scans `META-INF/spring.factories` during startup. Our `CoreSecurityAutoConfiguration` class is registered there. Spring Boot creates all security beans automatically - JwtTokenProvider, filters, exception handlers. Consumer applications just add the dependency, and security is configured. No manual bean creation needed."

**Q: What design patterns did you use?**
> "Several patterns: Auto-Configuration for Spring Boot integration, Strategy for configurable security, Chain of Responsibility for filter chain, Template Method in OncePerRequestFilter, Factory for token generation, Adapter for UserDetailsService, and AOP for cross-cutting concerns like exception handling."

### Security Implementation

**Q: How does JWT authentication work in your system?**
> "When users login, we authenticate credentials via Spring Security's AuthenticationManager. On success, we generate a JWT containing userId, username, and roles, signed with HMAC-SHA512. The token is returned to the client. For subsequent requests, our JwtAuthenticationFilter extracts the token, validates signature and expiration, loads user details, and sets authentication in SecurityContext. Controllers then have access to the authenticated user."

**Q: Why use BCrypt for passwords?**
> "BCrypt is an adaptive hashing algorithm specifically designed for passwords. It's slow by design to resist brute-force attacks. Each password gets a unique salt preventing rainbow table attacks. The work factor can be increased over time as computing power grows. It's industry standard and battle-tested."

**Q: How do you handle authorization?**
> "We use role-based access control with Spring Security. Roles are stored in the database and mapped to GrantedAuthorities. The JWT contains role claims. We use method-level security with @PreAuthorize annotations. For example, @PreAuthorize('hasRole(ADMIN)') ensures only admins can access certain endpoints. Spring Security's AOP interceptor checks permissions before method execution."

### Production Readiness

**Q: How is this production-ready?**
> "Several aspects make it production-ready: comprehensive error handling with trace IDs for debugging, security audit logging for compliance, stateless JWT for horizontal scaling, configurable settings via application.yml, BCrypt for password security, CORS support, defensive coding with input validation, thread-safe implementation, and proper exception handling that doesn't leak sensitive information."

**Q: How would you scale this?**
> "The stateless JWT design enables horizontal scaling. No server-side sessions mean requests can go to any instance. JWT validation is fast - no database lookup needed. For high traffic, we could add Redis caching for user details, implement token refresh mechanism, use rate limiting, and deploy behind a load balancer. The starter supports all this without modification."

**Q: What about testing?**
> "The modular design enables comprehensive testing. Unit tests for JwtTokenProvider validation logic, integration tests for filter chain, controller tests with MockMvc and security context, and end-to-end tests for full authentication flow. The starter includes test utilities. Consumer applications can mock security for business logic tests."

### Clean Code & Principles

**Q: How did you ensure clean code?**
> "I followed SOLID principles throughout. Single Responsibility - each class has one purpose. Open/Closed - starter is extensible via bean overrides. Liskov Substitution - interfaces properly implemented. Interface Segregation - focused interfaces. Dependency Inversion - depends on abstractions. Also used meaningful names, comprehensive documentation, consistent formatting, and immutable objects where possible."

**Q: Why separate the starter from the sample application?**
> "This demonstrates the real-world use case. The starter is a reusable library, completely independent. The sample application is a consumer, showing how to integrate. This separation proves the starter works without tight coupling. In a real organization, the starter would be a separate repository, published to a Maven repository, and consumed by multiple microservices."

---

## 🚀 Production Deployment Checklist

- [ ] Change JWT secret to strong random key (min 256 bits)
- [ ] Store secret in environment variable or secrets manager
- [ ] Set `security.expose-detailed-errors: false`
- [ ] Configure CORS allowed origins restrictively
- [ ] Enable HTTPS/TLS
- [ ] Set up proper logging infrastructure
- [ ] Configure token expiration appropriately
- [ ] Implement token refresh mechanism
- [ ] Add rate limiting
- [ ] Set up monitoring and alerts
- [ ] Use production database (not H2)
- [ ] Implement database migrations (Flyway/Liquibase)
- [ ] Add API documentation (Swagger/OpenAPI)
- [ ] Set up health checks
- [ ] Configure proper session timeout
- [ ] Implement account lockout policy
- [ ] Add password complexity requirements
- [ ] Set up backup and disaster recovery
- [ ] Perform security audit
- [ ] Load testing

---

## 📚 Further Enhancements

### Potential Extensions

1. **Token Refresh**
   - Refresh token implementation
   - Automatic token renewal

2. **OAuth2 Support**
   - Social login (Google, GitHub)
   - OAuth2 client integration

3. **Multi-Tenancy**
   - Tenant-specific security
   - Database per tenant

4. **Advanced Authorization**
   - Permission-based access control
   - Attribute-based access control (ABAC)

5. **Security Features**
   - Two-factor authentication (2FA)
   - Account lockout after failed attempts
   - Password reset flow
   - Email verification

6. **Observability**
   - Metrics with Micrometer
   - Distributed tracing
   - Advanced audit trails

---

## 📖 References

- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [Spring Boot Auto-Configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/using.html#using.auto-configuration)
- [JWT Specification (RFC 7519)](https://tools.ietf.org/html/rfc7519)
- [OWASP Security Best Practices](https://owasp.org/www-project-top-ten/)
- [Clean Architecture by Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)

---

## 👨‍💻 Author

**Senior Backend Engineer**
- Enterprise-grade Spring Boot applications
- Production-ready security implementations
- Clean architecture and design patterns

---

## 📄 License

This is a demonstration project for interview purposes, showcasing production-ready code and enterprise design patterns.

---

## ✨ Summary

This project demonstrates:
- ✅ Reusable Spring Boot Starter creation
- ✅ JWT authentication implementation
- ✅ Role-based authorization
- ✅ Clean architecture principles
- ✅ Cross-cutting concerns abstraction
- ✅ Production-ready code quality
- ✅ Comprehensive documentation
- ✅ Enterprise design patterns

Perfect for demonstrating senior-level backend engineering capabilities! 🎯
