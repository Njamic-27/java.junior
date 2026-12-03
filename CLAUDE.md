# CLAUDE.md

Restaurant order management on top of the Abysalto Spring Boot skeleton
(package `hr.abysalto.hiring.api.junior`). Java 17, Spring Boot 3.4, Spring Data JDBC, H2.

## Assignment requirements (source of truth)

Users must be able to:
- add new orders
- view existing orders
- change order status (waiting, preparing, done)
- calculate the order total
- sort orders by total amount

Each order has: buyer name, status, order time, payment option, delivery address, contact number,
note, list of items (name, quantity, price), total amount and currency.
Data must be stored in and read from the database.

Evaluated on: project structure, OOP principles, code quality (DRY, KISS, YAGNI),
commits made during development, README with run instructions.

## Git workflow

- Never commit directly to `main`. All work happens on a branch and goes into `main` through a pull request
  merged with a merge commit (`gh pr merge --merge --delete-branch`).
- Branch names: `feature/...`, `fix/...`, `refactor/...`, `chore/...`, `docs/...` (kebab-case).
- **Commit message format:** `<branch-name> | <Imperative summary in English>`
  - Example: `feature/order-api | Add endpoint for changing order status`
  - Merge commits follow the same format: `<branch-name> | Merge pull request #N`
- Small, focused commits: one logical change per commit. The project must build after every commit.
- **No AI attribution anywhere:** no `Co-Authored-By` trailer, no "Generated with Claude Code"
  or similar lines in commit messages, PR titles or PR descriptions.
- PR title uses the same `<branch-name> | <summary>` format. PR body: what changed, why, and how to test it.

## Coding principles

- **OOP:** behaviour lives in the domain model, not in controllers
  (e.g. `Order.calculateTotal()`, `Order.changeStatus(...)`, `OrderItem.lineTotal()`).
  Encapsulate state, program to interfaces (`OrderManager` -> `OrderManagerImpl`).
- **DRY:** one place for each concern - mapping in DTO `from(...)` factory methods,
  error handling in one `@RestControllerAdvice`, business logic shared by REST and Thymeleaf controllers
  through the same manager.
- **KISS:** use what Spring Data JDBC gives out of the box (derived queries, `Sort`, enum mapping);
  no extra layers, frameworks or patterns without a concrete need.
- **YAGNI:** implement only what the assignment or the agreed plan asks for.

## Project structure

```
hr.abysalto.hiring.api.junior
├── configuration   Spring configuration (security, Swagger)
├── controller      REST controllers under /api/** and separate Thymeleaf view controllers
├── manager         service layer (existing skeleton convention: XxxManager + XxxManagerImpl)
├── repository      Spring Data JDBC repositories
├── model           domain entities and enums
├── dto             request/response records (entities are never exposed by the API)
└── exception       domain exceptions and the global exception handler
```

## Code conventions

- Constructor injection (`@RequiredArgsConstructor` + `private final`), no field `@Autowired` in new code.
- `BigDecimal` for money, never `double`. Database money columns are `DECIMAL(12,2)`.
- Validate request DTOs with Jakarta Bean Validation and `@Valid`.
- Errors are returned as `ProblemDetail` (400 validation, 404 not found, 409 invalid state).
- Annotate REST endpoints for Swagger the same way the existing controllers do.
- Code, comments, commit messages and README are in English.

## Testing and verification

- `./mvnw clean verify` must pass before every commit (Windows: `mvnw.cmd`).
- New logic comes with tests: plain JUnit for domain logic, Mockito for managers,
  `@DataJdbcTest` for repositories, `@WebMvcTest` / `@SpringBootTest` + MockMvc for controllers.
- Run: `./mvnw spring-boot:run`, Swagger UI at http://localhost:8080/swagger-ui/index.html,
  login `user` / `password`.
