# Task & Worklog Management System

A Spring Boot REST API for managing employees, tasks, worklogs, business rules, and dashboard metrics.

## Overview

The Task & Worklog Management System is a backend application designed to manage employee assignments, task progress, and daily work hours.

The system provides REST APIs for:

- Employee management
- Task management
- Worklog tracking
- Task status management
- Overdue task detection
- Dashboard metrics
- Business rule validation
- API documentation using Swagger/OpenAPI

---

## Features

### Employee Management

- Create employees
- View employee details
- List employees
- Update employee information
- Activate/deactivate employees
- Unique employee code validation
- Unique email validation
- Employee search and status management

### Task Management

- Create tasks
- View task details
- List tasks
- Update tasks
- Assign tasks to employees
- Update task status
- Filter tasks by status
- Filter tasks by employee
- Sort tasks by due date
- Detect overdue tasks
- Prevent deletion of tasks containing worklogs

### Worklog Management

- Add worklogs to tasks
- View task worklogs
- Update worklogs
- Delete worklogs
- Track hours worked
- Validate work dates
- Enforce daily work-hour limits

### Dashboard

The dashboard provides aggregated project metrics including:

- Total employees
- Active employees
- Inactive employees
- Total tasks
- Open tasks
- In-progress tasks
- Completed tasks
- Cancelled tasks
- Overdue tasks
- Total hours logged

---

## Business Rules

The following business rules are implemented:

| Rule | Description |
|------|-------------|
| BR-01 | Only active employees can be assigned tasks |
| BR-02 | Worklogs cannot be added to completed or cancelled tasks |
| BR-03 | A task must have at least one worklog before it can be completed |
| BR-04 | Tasks with worklogs cannot be deleted |
| BR-05 | Task due date cannot be before the start date |
| BR-06 | Worklog date cannot be in the future |
| BR-07 | Maximum 12 worklog hours per employee per day |
| BR-08 | First worklog automatically changes OPEN task to IN_PROGRESS |
| BR-09 | Overdue tasks are identified based on due date and task status |
| BR-10 | Employee code and email must be unique |

---

## Technology Stack

| Technology | Purpose |
|------------|---------|
| Java 17 | Programming language |
| Spring Boot 3.x | Backend framework |
| Spring Data JPA | Database persistence |
| Hibernate | ORM |
| H2 Database | Development database |
| Maven | Build and dependency management |
| JUnit 5 | Testing |
| Mockito | Unit testing |
| Swagger / OpenAPI | API documentation |

---

## Project Structure

```text
Task-Worklog-Management-System
│
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com.newgen.task_worklog_management_system
│   │   │       │
│   │   │       ├── controller
│   │   │       ├── dto
│   │   │       ├── entity
│   │   │       ├── enums
│   │   │       ├── exception
│   │   │       ├── mapper
│   │   │       ├── repository
│   │   │       └── service
│   │   │
│   │   └── resources
│   │       └── application.yml
│   │
│   └── test
│
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .gitignore
└── README.md

---

## Architecture

The application follows a layered architecture:

```text
Client / Swagger UI
        |
        v
   Controllers
        |
        v
     Services
        |
        v
   Repositories
        |
        v
     Database
```

### Controller Layer

Handles HTTP requests and responses.

### Service Layer

Contains the main business logic and business rule validation.

### Repository Layer

Provides database access using Spring Data JPA.

### Entity Layer

Represents the database tables and relationships.

### DTO Layer

Handles request and response objects between the API and client.

### Mapper Layer

Converts entities to DTOs and DTOs to entities.

### Exception Layer

Provides centralized handling of application and business exceptions.

---

## Entity Relationships

```text
Employee
   |
   | 1
   |
   | *
  Task
   |
   | 1
   |
   | *
 Worklog
```

- One employee can be assigned multiple tasks.
- One task belongs to an assigned employee.
- One task can contain multiple worklogs.
- Each worklog belongs to one task.

---

## API Endpoints

### Employees

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/employees` | Create employee |
| GET | `/api/employees` | List/search employees |
| GET | `/api/employees/{id}` | Get employee |
| PUT | `/api/employees/{id}` | Update employee |
| PATCH | `/api/employees/{id}/status` | Activate/deactivate employee |

### Tasks

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tasks` | Create task |
| GET | `/api/tasks` | List/filter tasks |
| GET | `/api/tasks/{id}` | Get task |
| GET | `/api/tasks/overdue` | Get overdue tasks |
| PUT | `/api/tasks/{id}` | Update task |
| PATCH | `/api/tasks/{id}/status` | Update task status |
| DELETE | `/api/tasks/{id}` | Delete eligible task |

### Worklogs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tasks/{taskId}/worklogs` | Add worklog |
| GET | `/api/tasks/{taskId}/worklogs` | List task worklogs |
| PUT | `/api/worklogs/{id}` | Update worklog |
| DELETE | `/api/worklogs/{id}` | Delete worklog |

### Dashboard

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/dashboard/summary` | Get dashboard summary |

---

## Running the Application

### Prerequisites

Install:

- Java 17 or later
- IntelliJ IDEA / Eclipse
- Maven, or use the included Maven Wrapper

### Verify Java

```bash
java -version
```

---

## Clone the Repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
```

Navigate to the project:

```bash
cd Task-Worklog-Management-System
```

---

## Build the Project

### Windows

```powershell
.\mvnw.cmd clean install
```

### Linux / macOS

```bash
./mvnw clean install
```

---

## Run the Application

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

Alternatively, run the main Spring Boot application class from IntelliJ IDEA.

---

## API Documentation

After starting the application, Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

Swagger can be used to:

- View all APIs
- View request/response models
- Execute API requests
- Test business rules
- Verify API responses

---

## H2 Database

The application uses H2 as the development database.

### H2 Console

```text
http://localhost:8080/h2-console
```

Use the database configuration defined in:

```text
src/main/resources/application.yml
```

> Do not commit production credentials or sensitive database configuration to GitHub.

---

## Testing

The application can be tested using:

- Swagger UI
- JUnit 5
- Mockito
- End-to-end API testing

### Build and Run Tests

Windows:

```powershell
.\mvnw.cmd test
```

Linux / macOS:

```bash
./mvnw test
```

---

## Example End-to-End Workflow

```text
Create Employee
      |
      v
Assign Employee
      |
      v
Create Task
      |
      v
Task Status = OPEN
      |
      v
Add Worklog
      |
      v
Task Status = IN_PROGRESS
      |
      v
Add Required Worklogs
      |
      v
Complete Task
      |
      v
Task Status = COMPLETED
      |
      v
Dashboard Updated
```

---

## Project Status

- Employee Management
- Task Management
- Worklog Management
- Task Status Management
- Overdue Task Detection
- Dashboard Summary
- Business Rule Validation
- REST APIs
- Swagger/OpenAPI Documentation
- H2 Database
- Exception Handling
- Git Version Control
