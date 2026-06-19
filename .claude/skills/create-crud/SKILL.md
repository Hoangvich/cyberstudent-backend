# SKILL: Create a new CRUD Module

## PURPOSE
To standardise the creation of new features (Entities) requiring CRUD (Create, Read, Update, Delete) operations in the CyberStudent project.

## INSTRUCTIONS FOR AI
When asked to "create a new entity with CRUD" or similar, follow these steps strictly in order:

### 1. Create the JPA Entity
- Create the class in `entity/`.
- Add `@Entity` and `@Table`.
- Define fields, `@Id`, `@Column` mappings.

### 2. Create the Repository
- Create an interface in `repository/` extending `JpaRepository<EntityName, IdType>`.

### 3. Create DTOs (Request & Response)
- Create `EntityRequest` in `dto/request/` with validation annotations (`@NotBlank`, `@NotNull`, etc.).
- Create `EntityResponse` in `dto/response/`.

### 4. Create the Service
- Create `EntityService` in `service/`.
- Inject the repository.
- Write methods for `getAll`, `getById`, `create`, `update`, `delete`.
- Add `@Transactional` to `create` and `update` methods.
- Ensure to check if an ID already exists before creating.

### 5. Create the Controller
- Create `EntityController` in `controller/` annotated with `@RestController` and `@RequestMapping("/api/...")`.
- Inject the service.
- Map endpoints (`@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`).
- Use `@Valid` and `@RequestBody` for POST/PUT.

### 6. Review Security Rules
- Open `security/SecurityConfig.java`.
- Ensure the new `/api/entityname` is correctly protected. By default:
  - `GET` requires `hasAnyRole("ADMIN", "GIAO_VIEN")`
  - `POST/PUT/DELETE` requires `hasRole("ADMIN")`
- If the default wildcard rule `requestMatchers("/api/**").hasRole("ADMIN")` covers it, no explicit addition is needed, but ALWAYS double check.

## COMPLETION
After completing the steps, summarize the changes and ask the user to verify by starting the server.
