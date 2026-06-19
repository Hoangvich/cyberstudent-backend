# SKILL: Review Security Rules

## PURPOSE
To audit the project and ensure there are no security loopholes where a user with `GIAO_VIEN` role could accidentally access an admin-only endpoint.

## INSTRUCTIONS FOR AI
When asked to "review security" or "audit permissions":

1. **Scan Controllers:** List all `@RestController` classes and identify all `@PostMapping`, `@PutMapping`, `@DeleteMapping` endpoints.
2. **Check Global Config:** Open `SecurityConfig.java` and read the `securityFilterChain` bean.
3. **Analyze Matchers:**
   - Verify that all data mutating endpoints fall under a rule that strictly enforces `hasRole("ADMIN")`.
   - Verify that public endpoints (login, register) are under `permitAll()`.
   - Ensure the catch-all `.anyRequest().authenticated()` is at the very end.
4. **Identify Flaws:** If an endpoint like `POST /api/something` is accidentally matched by `permitAll()` or `hasAnyRole("ADMIN", "GIAO_VIEN")`, flag it as a CRITICAL SECURITY VULNERABILITY.
5. **Report:** Output a markdown report detailing safe endpoints and vulnerable endpoints, proposing fixes for the vulnerabilities.
