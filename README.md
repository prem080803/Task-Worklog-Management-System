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
