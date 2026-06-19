# System Architecture: CyberStudent

This document outlines the core architecture and request lifecycle of the CyberStudent application. 
AI assistants should reference this to understand the systemic interactions before modifying core components.

## 1. Request Lifecycle (Security & Flow)
The application follows a strict layer-by-layer request processing model.

1. **Client Request**: Browser sends an HTTP Request with an `Authorization: Bearer <JWT>` header.
2. **Security Filter (`JwtAuthFilter`)**:
   - Intercepts the request.
   - Validates the token format.
   - Extracts the username.
3. **Authentication Loader (`CustomUserDetailsService`)**:
   - Queries the `UserAccountRepository` to verify the user exists in the database.
   - Wraps the DB entity in a `UserPrincipal`.
4. **Token Validation (`JwtService`)**:
   - Verifies the cryptographic signature of the token.
   - Checks expiration.
5. **Authorization (`SecurityConfig`)**:
   - If token is valid, establishes the `SecurityContext`.
   - Evaluates the URL against Role rules (e.g., `GIAO_VIEN` vs `ADMIN`).
   - Rejects unauthorized access with `HTTP 403 Forbidden` or `HTTP 401 Unauthorized`.
6. **Controller Layer**: Parses path variables and JSON bodies. Calls the Service.
7. **Service Layer**: Executes business logic and database queries.
8. **Repository Layer**: Hibernate/Spring Data JPA translates method calls to MySQL queries.

## 2. Authentication Mechanism
We use **Stateless JWT Authentication**. 
- The server does not maintain user sessions in memory (No `JSESSIONID`).
- Passwords are one-way hashed using `BCrypt`.
- A successful login via `AuthService` issues a JWT signed with a secret key.

## 3. Two-Tier Authorization
- `ADMIN`: Full access (Read, Write, Delete).
- `GIAO_VIEN`: Read-only access.
- Frontend UI enforces this by hiding UI elements.
- Backend API enforces this mathematically via `SecurityFilterChain`. Both must remain in sync.

## 4. Large Object Handling (Images)
- Images (like Class photos) are stored directly in the MySQL database as `LONGBLOB` using `byte[]`.
- To prevent Out-Of-Memory errors and slow queries, the `@Lob` field in Entities MUST be marked with `@Basic(fetch = FetchType.LAZY)`.
- Image serving is handled via a dedicated `GET /.../anh` endpoint that responds with binary data and the correct `Content-Type` header, allowing `<img src="API_URL">` to work natively in the browser.
