# CyberStudent Project Memory & Context

## 🎯 PROJECT OVERVIEW
A Spring Boot and Vanilla Web stack project for managing a student information system (CyberStudent).
The project includes a 2-tier authorization system (ADMIN and GIAO_VIEN) with JWT based stateless authentication.

## 🛠 TECH STACK
- **Backend**: Java 17, Spring Boot 3.x, Spring Data JPA, Spring Security, io.jsonwebtoken.
- **Database**: MySQL.
- **Frontend**: HTML5, Vanilla CSS, Vanilla JavaScript (No React, No Tailwind, No modern build tools like Webpack/Vite).

## ⚠️ ARCHITECTURE RULES & GUARDRAILS
1. **Security**: 
   - ALWAYS use `BCryptPasswordEncoder` for storing passwords.
   - Use stateless JWT. Do not configure sessions (`SessionCreationPolicy.STATELESS`).
2. **REST API Guidelines**:
   - Return clean JSON. Do NOT return stack traces in responses. Let `GlobalExceptionHandler` handle all exceptions.
   - Separate Entities from DTOs. Never accept or return raw JPA Entities in `Controller` methods directly, except for simple reads. Prefer `Request` and `Response` DTOs in `com.example.cyberstudent.dto`.
3. **Database Rules**:
   - Primary Keys: Use `String` (manual) or `Long` (auto-increment `IDENTITY`) depending on business rules. (E.g. `maGv`, `maHs` are Strings).
   - Use `@Lob @Basic(fetch = FetchType.LAZY)` for large binary fields (like `anhLop` LONGBLOB) to prevent memory issues during `findAll()`.
4. **Frontend Rules**:
   - Write pure Vanilla JS. Use `fetch` API.
   - All fetch requests must include the JWT token using `CyberAuth.authHeaders()`.

## 📁 KEY DIRECTORIES
- `src/main/java/.../entity/`: Database schema mapping.
- `src/main/java/.../security/`: JWT and Spring Security configuration.
- `src/main/java/.../controller/`: REST API endpoints.
- `src/main/java/.../service/`: Core business logic.
- `src/main/resources/static/`: Frontend web application.
- `.claude/skills/`: Automated workflows for AI assistants.
- `docs/`: System architecture documentation.
