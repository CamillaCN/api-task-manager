# Task Manager API

A simple task management API built with Spring Boot and PostgreSQL.

The goal of this project was to practice building a REST API using common backend development patterns such as layered architecture, validation, exception handling, database integration, and automated testing.

## Technologies

* Java 17
* Spring Boot 3
* Spring Data JPA
* Hibernate
* PostgreSQL
* Bean Validation
* Swagger / OpenAPI
* Lombok
* JUnit 5
* Mockito

## Features

* Create, update, delete and retrieve tasks
* Filter tasks by status and priority
* Search tasks by title
* Request validation
* Centralized exception handling
* API documentation with Swagger
* Unit tests for service layer

## Task Status

* PENDING
* IN_PROGRESS
* DONE
* CANCELLED

## Task Priority

* LOW
* MEDIUM
* HIGH

## Running the project

### Clone the repository

```bash
git clone <repository-url>
cd task-manager-api
```

### Create the database

```sql
CREATE DATABASE taskmanager;
```

### Configure PostgreSQL

Update the database connection in:

```text
src/main/resources/application.yml
```

Example:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/taskmanager
    username: postgres
    password: postgres
```

### Start the application

```bash
./mvnw spring-boot:run
```

The application will be available at:

```text
http://localhost:8080
```

Swagger documentation:

```text
http://localhost:8080/swagger-ui.html
```

## Main Endpoints

| Method | Endpoint          |
| ------ | ----------------- |
| GET    | /api/tasks        |
| GET    | /api/tasks/{id}   |
| POST   | /api/tasks        |
| PUT    | /api/tasks/{id}   |
| DELETE | /api/tasks/{id}   |
| GET    | /api/tasks/search |

### Example Request

```json
{
  "title": "Finish Spring Boot project",
  "description": "Complete portfolio API",
  "status": "IN_PROGRESS",
  "priority": "HIGH",
  "dueDate": "2026-06-30T23:59:00"
}
```

## Running Tests

```bash
./mvnw test
```

## Project Structure

```text
src/main/java/com/portfolio/taskmanager

├── controller
├── service
├── repository
├── model
├── dto
└── exception
```

## Notes

This project follows a layered architecture separating controllers, business rules and data access. The focus was to keep the codebase simple, readable and easy to maintain while applying common Spring Boot development practices.
