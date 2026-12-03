# Restaurant Orders API

Abysalto technical assignment (Junior Backend Developer): a restaurant order management module
built on top of the provided Spring Boot skeleton.

## Requirements

- JDK 17 or newer (`JAVA_HOME` must point to it)
- No Maven installation needed: the project ships with the Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Build

```bash
./mvnw clean install        # Linux / macOS / Git Bash
mvnw.cmd clean install      # Windows (cmd / PowerShell)
```

This compiles the project and runs all tests.

## Run

```bash
./mvnw spring-boot:run
```

The application starts on `http://localhost:8080` with an in-memory H2 database,
so all data is reset on every restart.

> Database tables are currently created by calling `POST /init-data/` (e.g. from Swagger UI)
> after startup. Call it once before using the buyer endpoints.

| What       | URL                                           | Credentials         |
|------------|-----------------------------------------------|---------------------|
| Swagger UI | http://localhost:8080/swagger-ui/index.html   | none                |
| Buyers UI  | http://localhost:8080/buyer/                  | `user` / `password` |
| Health     | http://localhost:8080/actuator/health         | `user` / `password` |

## Tech stack

Java 17, Spring Boot 3.4, Spring Data JDBC, H2, Spring Security, Thymeleaf, springdoc-openapi, Lombok.
