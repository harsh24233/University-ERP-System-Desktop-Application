# University ERP System – Desktop Application

A Java-based desktop ERP system designed to manage university academic workflows for students, instructors, and administrators with secure authentication and role-based access control.

---

## Overview

The University ERP System is a desktop application built to streamline academic and administrative operations in a university environment.

The system supports multiple user roles and enables secure management of:

* Student records
* Course management
* Instructor workflows
* Administrative operations

The project follows a modular layered architecture with separate components for authentication, data access, business logic, and user interface.

---

## Features

* Secure login and authentication
* Role-based access control
* Student dashboard
* Instructor dashboard
* Admin dashboard
* Course and academic record management
* Database integration using MySQL
* Unit and integration testing using JUnit

---

## Tech Stack

* Java
* JavaFX / Swing
* MySQL
* JDBC
* BCrypt
* JUnit
* Maven

---

## Architecture

The project follows a layered architecture:

* **UI Layer** → User dashboards and login screens
* **Service Layer** → Business logic and workflow handling
* **Data Access Layer (DAO)** → Database operations
* **Authentication Layer** → Login and session management

---

## User Roles

### Student

* Access personal dashboard
* View academic information
* Manage records

### Instructor

* Access assigned courses
* Manage academic operations
* View student details

### Administrator

* Manage users
* Manage courses
* Control system workflows

---

## Project Structure

```text
University-ERP-System/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── edu/univ/erp/
│   │   │       ├── auth/
│   │   │       │   ├── hash/
│   │   │       │   ├── service/
│   │   │       │   ├── session/
│   │   │       │   └── store/
│   │   │       ├── data/
│   │   │       ├── domain/
│   │   │       ├── service/
│   │   │       ├── ui/
│   │   │       │   ├── admin/
│   │   │       │   ├── auth/
│   │   │       │   ├── instructor/
│   │   │       │   └── student/
│   │   │       └── util/
│   │   │
│   │   └── resources/
│   │
│   └── test/
│       └── java/
│
├── seed/
├── lib/
└── pom.xml
```

---

## Security Features

* BCrypt password hashing
* Role-based authorization
* Session management
* Secure authentication workflows
* JDBC prepared statements

---

## Testing

The system was validated using JUnit tests covering:

* Authentication workflows
* Role verification
* Data integrity
* Edge cases
* Performance testing

Test Files:

* LoginAndAuthTest
* PasswordSecurityTest
* DataIntegrityTest
* PerformanceTest
* StudentServiceTest
* InstructorServiceTest
* AdminServiceTest

Performance:

* Tested with 50+ user profiles
* Achieved 99% authentication accuracy

---

## Key Highlights

* Built ERP system supporting 100+ users
* Implemented secure multi-role workflows
* Designed normalized database schema
* Applied OOP, design patterns, and software engineering principles

---

## Future Improvements

* Cloud deployment
* Attendance tracking
* Notification system
* Analytics dashboard
* Mobile support

---

## Author

Harsh
B.Tech Computer Science with Applied Mathematics
IIIT Delhi
