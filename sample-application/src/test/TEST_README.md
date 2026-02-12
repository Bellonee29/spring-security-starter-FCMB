# Integration Tests

This package contains comprehensive integration tests for the Spring Security Starter sample application.

## Test Structure

```
src/test/
├── java/com/sample/app/
│   ├── BaseIntegrationTest.java                    # Base class for all tests
│   └── controller/
│       ├── PublicEndpointIntegrationTest.java      # Public endpoints (no auth)
│       ├── AuthenticationIntegrationTest.java      # Login & authentication
│       ├── UserEndpointIntegrationTest.java        # User endpoints (auth required)
│       ├── AdminEndpointIntegrationTest.java       # Admin endpoints (ROLE_ADMIN)
│       └── JwtTokenIntegrationTest.java            # JWT token validation
└── resources/
    └── application-test.yml                        # Test configuration
```

## Test Coverage

### PublicEndpointIntegrationTest
- Access health endpoint without authentication
- Return 401 when accessing protected endpoint without token

### AuthenticationIntegrationTest
- Login successfully with valid credentials
- Login with email instead of username
- Return 401 with invalid credentials
- Return 401 with non-existent user
- Return 400 with blank username

### UserEndpointIntegrationTest
- Get current user with valid token
- Return 401 when accessing /me without token
- Update user profile successfully
- Change password successfully

### AdminEndpointIntegrationTest
- Admin should access all users endpoint
- Regular user should be denied access to admin endpoint
- Get paginated users
- Get user by ID
- Create new user
- Update user
- Disable user
- Enable user
- Lock user
- Unlock user
- Delete user
- Get system statistics

### JwtTokenIntegrationTest
- Accept valid JWT token
- Reject request without Bearer prefix
- Reject invalid JWT token
- Reject malformed JWT token

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=AuthenticationIntegrationTest
```

### Run Tests in a Package
```bash
mvn test -Dtest=com.sample.app.controller.*
```

### Run Tests with Coverage
```bash
mvn test jacoco:report
```

### Run Tests in IDE
- **IntelliJ IDEA**: Right-click on test class/method → Run
- **Eclipse**: Right-click on test class/method → Run As → JUnit Test
- **VS Code**: Click the play button next to test class/method

## Test Configuration

Tests use a separate H2 in-memory database configured in `application-test.yml`:
- Database: `jdbc:h2:mem:testdb`
- Auto-configuration: Disabled audit logging for faster tests
- Profile: `test`

## BaseIntegrationTest

All test classes extend `BaseIntegrationTest` which provides:
- Auto-configured MockMvc for HTTP testing
- Pre-created test users (admin and regular user)
- Pre-generated JWT tokens
- Clean database before each test
- Common test utilities

### Test Users

**Admin User:**
- Username: `admin`
- Email: `admin@test.com`
- Password: `admin123`
- Role: `ROLE_ADMIN`
- Token: Available as `adminToken`

**Regular User:**
- Username: `user`
- Email: `user@test.com`
- Password: `user123`
- Role: `ROLE_USER`
- Token: Available as `userToken`

## Writing New Tests

Example test:
```java
@DisplayName("My New Test Suite")
class MyIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should do something")
    void shouldDoSomething() throws Exception {
        mockMvc.perform(get("/api/my-endpoint")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }
}
```

## Test Annotations

- `@SpringBootTest` - Loads full application context
- `@AutoConfigureMockMvc` - Auto-configures MockMvc
- `@ActiveProfiles("test")` - Uses test profile
- `@DisplayName` - Readable test names
- `@Test` - Marks method as test
- `@BeforeEach` - Runs before each test

## Assertions

Common assertions used:
```java
// Status codes
.andExpect(status().isOk())
.andExpect(status().isUnauthorized())
.andExpect(status().isForbidden())
.andExpect(status().isCreated())

// JSON path
.andExpect(jsonPath("$.success").value(true))
.andExpect(jsonPath("$.data.username").value("admin"))
.andExpect(jsonPath("$.data", hasSize(2)))
```

## Troubleshooting

### Tests Failing with Connection Errors
- Check H2 database configuration in `application-test.yml`
- Ensure test profile is active

### Tests Failing with Bean Not Found
- Check that `@SpringBootTest` is present
- Verify all required beans are available in test context

### JWT Token Issues
- Check token generation in `BaseIntegrationTest`
- Verify JWT secret is configured correctly in test config

## Best Practices

1. Use meaningful test names with `@DisplayName`
2. Test both success and failure scenarios
3. Test authorization (admin vs regular user)
4. Clean database before each test (done in BaseIntegrationTest)
5. Use `@Transactional` for tests that modify data
6. Assert on specific JSON fields, not just status codes
7. Keep tests independent (don't rely on execution order)

## Coverage Goals

Aim for:
- **Line Coverage**: > 80%
- **Branch Coverage**: > 70%
- **Method Coverage**: > 85%

## CI/CD Integration

Tests run automatically on:
- Pull requests
- Commits to main branch
- Release builds

Configure in your CI/CD pipeline:
```yaml
# Example GitHub Actions
- name: Run Tests
  run: mvn test
  
- name: Generate Coverage Report
  run: mvn jacoco:report
```
