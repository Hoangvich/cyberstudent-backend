# SKILL: Write and Run Unit Tests

## PURPOSE
To standardise the creation and execution of Unit Tests and Integration Tests for the CyberStudent Spring Boot application.

## INSTRUCTIONS FOR AI
When asked to "viết test" (write tests), "kiểm thử" (test), or apply the "write-tests" skill to a specific class/feature, follow these strict guidelines:

### 1. Identify the Target
Determine if the target is a `Service`, `Controller`, or `Repository`.

### 2. Location
- All test files MUST be placed in `src/test/java/com/example/cyberstudent/...` following the same package structure as the source code.
- File naming convention: `[TargetClassName]Test.java` (e.g., `LopHocServiceTest.java`).

### 3. Testing Stack & Rules
- **Framework**: Use **JUnit 5** (`@Test`, `@BeforeEach`, `@ExtendWith(MockitoExtension.class)`). Do NOT use JUnit 4.
- **Mocking**: Use **Mockito** (`@Mock`, `@InjectMocks`, `Mockito.when()`, `Mockito.verify()`).
- **Testing Services**: Isolate the service by mocking all injected Repositories and `JwtService` if applicable.
- **Testing Controllers**: Use **MockMvc** (`@WebMvcTest`). You MUST mock the `JwtAuthFilter` and provide a mock `UserPrincipal` or bypass security context for unit testing the controller logic. Use `MockMvcRequestBuilders`.

### 4. Code Quality
- Ensure both *Happy Path* (success scenarios) and *Edge Cases* (exceptions, null values, BadCredentials) are tested.
- Assertions should use `org.junit.jupiter.api.Assertions.*`.

### 5. Running the Tests
- After writing the test, use the terminal to run the test and verify it passes.
- Command to run all tests: `.\mvnw test`
- Command to run a specific test: `.\mvnw test -Dtest=ClassNameTest`

## COMPLETION
After the tests pass successfully, present the results to the user and explain what scenarios were covered.
