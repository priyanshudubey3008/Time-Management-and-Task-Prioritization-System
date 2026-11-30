# Time Management and Task Prioritization System

Java GUI-based application developed for the GUVI Java Programming Project Review 2. The system helps users manage tasks, prioritize work, track time spent on tasks, and provides administrative features for managing categories and prioritization rules.

## Technology

- Java 17+
- Java Swing
- MySQL 8+
- JDBC / MySQL Connector/J
- Maven
- BCrypt (jBCrypt)

## Key Features

- User registration and login with User and Admin roles
- Task creation, status management and prioritization
- Task timer and time tracking
- Category management and administrative prioritization rules (Admin)
- System performance graph (Admin)
- MySQL persistent storage through JDBC
- Task ownership validation
- Secure password hashing using BCrypt

## Rubric Coverage and Code Mapping

1. **OOP**
   - Inheritance: `UserFrame`, `AdminFrame`, `LoginFrame`, and `RegisterFrame` extend `JFrame`.
   - Polymorphism and Generics: `PriorityService` uses generic programming for task prioritization.
   - Interfaces: `Repository<T, ID>` is implemented by `TaskDAO`; `Task` implements `Prioritizable`.
   - Exception Handling: custom exceptions `DatabaseOperationException` and `ValidationException`.
2. **Collections and Generics**
   - `List<Task>` for task collections and the generic `Repository<T, ID>` interface.
3. **Time Tracking and Synchronization**
   - Task timer in `UserFrame` using `javax.swing.Timer` and `AtomicLong`.
   - `SynchronizedTimeTracker` uses synchronized methods to accumulate time safely.
   - Database calls run in `SwingWorker` threads, not on the Swing Event Dispatch Thread.
4. **DAO Layer**
   - `UserDAO`, `TaskDAO`, `CategoryDAO`, `TimeLogDAO`, `RuleDAO`, `PerformanceDAO`.
5. **JDBC Connectivity**
   - `DatabaseConnection` manages JDBC connections; `DatabaseInitializer` creates the schema on first run.
6. **JDBC CRUD Operations**
   - `TaskDAO`: add, view, update status, update priority and delete with ownership validation.
   - `UserDAO`: registration and authentication.
   - `CategoryDAO`, `TimeLogDAO`, `RuleDAO`: category, time-log and rule operations.

## Security Improvements

- Passwords are hashed using BCrypt instead of plaintext.
- Normal users cannot select the `ADMIN` role while creating an account.
- Task update, priority update and delete operations verify the logged-in user's ownership.
- Database operations run off the Swing Event Dispatch Thread.

## Setup

### Requirements

- JDK 17 or later
- Maven 3.9+
- MySQL 8.0 running on `localhost:3306`

### Database Configuration

1. Make sure MySQL Server is running. The app connects as user `root`.
2. If your MySQL root user has a password, set the `DB_PASSWORD` environment variable before running:
   - Windows (PowerShell): `$env:DB_PASSWORD="your_password"`
   - Linux / macOS: `export DB_PASSWORD="your_password"`
3. On first start the application creates the `time_management` database and all tables from `src/main/resources/schema.sql`, then creates the default accounts. No manual SQL is needed. `database/schema.sql` is provided only for manual setup.

Important: do not upload database passwords or other secrets to GitHub.

### Run the Application

1. Open a terminal in the folder that contains `pom.xml`.
2. Compile: `mvn clean compile`
3. Run: `mvn exec:java`

### Default Accounts (demo only)

These accounts are created automatically for demonstration and testing. Change the admin password before any real deployment.

| Role | Email | Password |
|---|---|---|
| Admin | `admin@example.com` | `admin123` |
| User | `user@example.com` | `user123` |

Log in as Admin to see the admin dashboard and performance graph. New accounts created with Create Account are always normal users.

## Project Structure

```
TimeManagementSystem_Complete/
├── src/main/
│   ├── java/com/timemanager/
│   │   ├── dao/  exception/  gui/  model/  service/  util/
│   │   ├── Main.java
│   │   ├── DatabaseConnection.java
│   │   └── DatabaseInitializer.java
│   └── resources/schema.sql
├── database/schema.sql
├── pom.xml
├── .gitignore
└── README.md
```

## Database Design

| Table | Purpose |
|---|---|
| `users` | Accounts with role ADMIN or USER (BCrypt hash) |
| `categories` | Task categories managed by the admin |
| `prioritization_rules` | Importance and deadline weights set by the admin |
| `tasks` | User tasks linked to `users` and `categories` |
| `time_logs` | Start and end time entries for each task |

## Code Quality

- Modular package structure: GUI, model, service, DAO and utility layers
- Class-level Javadoc comments
- Reusable interfaces and generic classes
- Custom exception handling
- Maven dependency management

## Testing

The project was tested manually: `mvn clean compile`, then `mvn exec:java`, followed by registering a user, logging in as user and admin, adding, updating and deleting tasks, using the timer, and opening the admin screens.
