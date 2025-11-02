# User Management REST API
Spring Boot REST API for user management with complete CRUD operations.
## Features
- RESTful API design ✅
- JPA/Hibernate for database ✅
  ✅
- Bean Validation ✅
- Global Exception Handling ✅
- DTO Pattern
- 90%+ Test Coverage ✅
  ✅
- H2 In-Memory Database
## Tech Stack
- Java 17
- Spring Boot 3.2.0 - Spring Data JPA
- H2 Database
- JUnit 5 & Mockito - Maven
## API Endpoints
| Method | Endpoint | Description | |--------|----------|-------------|
| GET | /api/users | Get all users |
| GET | /api/users/{id} | Get user by ID |
| POST | /api/users | Create new user |
| PUT | /api/users/{id} | Update user |
| DELETE | /api/users/{id} | Delete user |
## Running Locally ```bash
mvn spring-boot:run ```
## Running Tests ```bash
mvn test
```
## Architecture
- **Controller Layer:** Handles HTTP requests
- **Service Layer:** Business logic
- **Repository Layer:** Database operations