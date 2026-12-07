# Time Management and Task Prioritization System

A Java-based application developed for the GUVI Java Programming Project. The system helps users organize tasks, prioritize work according to importance and deadlines, track time spent on tasks, and provides administrative features.

The project includes two application modules:

- **Java Swing Desktop Application**
- **Java Servlet-based Web Application**

## Project Overview

Managing tasks manually can make it difficult to track deadlines, identify important work, and monitor progress. This project provides a centralized solution for task management, automatic prioritization, time tracking, and administration.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17+ | Core programming language |
| Java Swing | Desktop GUI |
| Jakarta Servlets | Web application request handling |
| MySQL 8+ | Database |
| JDBC / MySQL Connector/J | Database connectivity |
| Maven | Build and dependency management |
| Apache Tomcat 10.1 | Web application deployment |
| BCrypt (jBCrypt) | Password hashing |
| JUnit 5 | Unit testing |

## Key Features

### User Features
- User registration and login
- User and Admin roles
- Task creation, viewing, updating, and deletion
- Task importance and deadline management
- Automatic task prioritization
- Task status management
- Category-based task organization
- Task timer and time tracking
- Persistent MySQL storage

### Administrator Features
- User management
- Category management
- Prioritization rule management
- Task performance overview
- Task status visualization

## Application Architecture

The project follows a layered architecture:

1. **Presentation Layer:** Java Swing GUI and Servlet web interface.
2. **Business Layer:** Task services, priority calculation, validation, and application logic.
3. **DAO / Repository Layer:** Database operations.
4. **Database Layer:** MySQL storage for users, tasks, categories, rules, and time logs.

## Task Prioritization Logic

The application calculates task priority using importance and deadline urgency.

### Importance Score

| Importance | Score |
|---|---:|
| HIGH | 100 |
| MEDIUM | 60 |
| LOW | 30 |

### Deadline Score

- Today or overdue: 100
- Future deadline: decreases by 5 points per remaining day
- Minimum deadline score: 10

### Final Formula

`Priority Score = (Importance Score × 0.6) + (Deadline Score × 0.4)`

Tasks are sorted in descending order of their calculated priority score.

## Review 1 – Java GUI Concepts and Implementation

The project demonstrates the following Java concepts and implementation practices.

### 1. Object-Oriented Programming (OOP)

- **Inheritance:** `UserFrame`, `AdminFrame`, `LoginFrame`, and `RegisterFrame` extend `JFrame`.
- **Interfaces:** `Repository<T, ID>` and `Prioritizable` provide interface-based design.
- **Implementation:** `Task` implements `Prioritizable`; `TaskDAO` implements the repository interface.
- **Exception Handling:** Custom exceptions such as `DatabaseOperationException` and `ValidationException` are used.

### 2. Collections and Generics

- `List<Task>` is used for task collections.
- `LinkedHashMap` is used for maintaining task status counts.
- Generic `Repository<T, ID>` supports reusable database access design.
- Generic type usage is included in priority-related services.

### 3. Multithreading and Synchronization

- `SwingWorker` handles database operations in background threads.
- `AtomicLong` maintains timer state.
- `SynchronizedTimeTracker` uses synchronized methods for time tracking.
- Background database operations help keep the Swing Event Dispatch Thread responsive.

### 4. Database Operation Classes

The DAO layer contains:

- `UserDAO`
- `TaskDAO`
- `CategoryDAO`
- `TimeLogDAO`
- `RuleDAO`
- `PerformanceDAO`

These classes organize database operations and separate data access from application logic.

### 5. JDBC Connectivity

- `DatabaseConnection` manages JDBC connections.
- MySQL Connector/J is used for database connectivity.
- `PreparedStatement` is used for parameterized SQL operations.

### 6. JDBC CRUD Operations

- `TaskDAO`: Task creation, retrieval, updates, and deletion.
- `UserDAO`: User registration and authentication.
- `CategoryDAO`: Category operations.
- `TimeLogDAO`: Time log operations.
- `RuleDAO`: Prioritization rule operations.
- `PerformanceDAO`: Performance and task status information.

## Review 2 – Java GUI Based Projects Rubric

| Evaluation Criteria | Marks | Project Implementation |
|---|---:|---|
| Servlet Implementation | 10 | Servlet-based web module, HTTP request handling, authentication, dashboard and admin routes |
| Code Quality & Execution | 5 | Java 17, OOP, modular packages, DAO, Maven, database integration and application execution |
| Innovation / Extra Effort | 2 | Automatic prioritization, task timer, time tracking, admin dashboard and performance information |

## Review 2 – Java Web Based Projects Rubric

| Evaluation Criteria | Marks | Project Implementation |
|---|---:|---|
| Code Quality & Testing | 10 | Modular code, DAO/Repository design, PreparedStatements, security checks, JUnit testing and documented manual testing |
| Teamwork & Collaboration | 5 | Technical implementation and integration independently handled by the project lead |
| Innovation / Extra Effort | 2 | Priority calculation, time tracking, role-based administration and database-driven reporting |

## Servlet Implementation

The web application includes the following servlet routes:

| Servlet | Route | Purpose |
|---|---|---|
| `LoginServlet` | `/login` | User authentication |
| `RegisterServlet` | `/register` | User registration |
| `TaskDashboardServlet` | `/dashboard` | Task dashboard |
| `AdminDashboardServlet` | `/admin` | Administrator dashboard |
| `LogoutServlet` | `/logout` | User logout |

The web module uses HTTP GET and POST request handling, session validation, role-based access, and protected administrative operations.

## Security Improvements

- Passwords are hashed using BCrypt.
- Normal users cannot select the `ADMIN` role during account registration.
- Task update and delete operations verify user ownership.
- PreparedStatements are used for database operations.
- Session checks protect authenticated pages.
- CSRF validation is used for protected administrative POST actions.
- User-provided output is escaped before HTML rendering.

## Database Design

| Table | Purpose |
|---|---|
| `users` | User accounts, roles, and password hashes |
| `categories` | Task categories |
| `prioritization_rules` | Task prioritization rules |
| `tasks` | User tasks, deadlines, importance, status, and priority |
| `time_logs` | Task time tracking records |

The application uses MySQL for persistent storage through JDBC and DAO classes.

## Project Structure

```text
TimeManagementSystem_Complete/
├── src/
│   ├── main/
│   │   ├── java/com/timemanager/
│   │   │   ├── dao/
│   │   │   ├── exception/
│   │   │   ├── gui/
│   │   │   ├── model/
│   │   │   ├── service/
│   │   │   ├── util/
│   │   │   ├── web/
│   │   │   ├── Main.java
│   │   │   ├── DatabaseConnection.java
│   │   │   └── DatabaseInitializer.java
│   │   └── resources/
│   │       └── schema.sql
│   └── test/
│       └── java/
├── database/
│   └── schema.sql
├── pom.xml
├── .gitignore
└── README.md
```

## Installation and Setup

### Requirements

- JDK 17 or later
- Maven 3.9+
- MySQL 8+
- Apache Tomcat 10.1 for the web application

### Step 1: Clone the Repository

```bash
git clone https://github.com/priyanshudubey3008/Time-Management-and-Task-Prioritization-System.git
```

Open the `TimeManagementSystem_Complete` directory containing `pom.xml`.

### Step 2: Configure MySQL

Make sure MySQL Server is running.

The application uses the database name:

`time_management`

Configure the database password through the `DB_PASSWORD` environment variable.

**Windows PowerShell:**

```powershell
$env:DB_PASSWORD="your_mysql_password"
```

**Linux / macOS:**

```bash
export DB_PASSWORD="your_mysql_password"
```

The project includes `DatabaseInitializer.java` and SQL schema resources for database initialization. Check the initialization configuration before running the application.

Never commit actual database passwords or other secrets to GitHub.

### Step 3: Build the Project

Open a terminal in the folder containing `pom.xml` and run:

```bash
mvn clean package
```

### Step 4: Run the Java Swing Application

```bash
mvn exec:java
```

### Step 5: Deploy the Web Application

After a successful Maven build, locate the generated WAR file in the `target` directory.

Deploy:

`target/time-management-system-1.0.war`

to the `webapps` directory of Apache Tomcat 10.1.

Start Tomcat and open:

```text
http://localhost:8080/time-management-system-1.0/login
```

Make sure MySQL and the database configuration are available before using database-dependent features.

## Testing

Run the automated tests using:

```bash
mvn test
```

The project includes JUnit 5 testing for web helper functionality through `WebUtilTest`.

Documented manual testing workflows include:

- User registration and login
- User and Admin access
- Task creation and status updates
- Task deletion
- Timer and time tracking
- Administrator dashboard operations
- Web application login and dashboard workflows

Automated test coverage and manual application testing are reported separately.

## Code Quality

- Modular package structure separating GUI, web, model, service, DAO, and utility layers.
- Reusable interfaces and generic classes.
- PreparedStatement-based database operations.
- Custom exception handling.
- Background database operations for Swing.
- Maven-based dependency management.
- Separation of business logic and database operations.

## Individual Contribution

The project was developed as a group project. The technical implementation, coding, database integration, debugging, and project integration were independently handled by the project lead.

No technical contribution is attributed to other members unless independently performed and verifiable.

## Future Scope

- Expanded automated test coverage.
- Additional integration tests.
- Enhanced reporting and analytics.
- Improved deployment and configuration support.

## GitHub Repository

[Time Management and Task Prioritization System](https://github.com/priyanshudubey3008/Time-Management-and-Task-Prioritization-System)

---

**GUVI Java Programming Project – Review 1 & Review 2**

