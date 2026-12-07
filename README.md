# Time Management and Task Prioritization System

A Java-based application developed for the GUVI Java Programming Project. It helps users organize tasks, prioritize work according to importance and deadlines, and track time spent on tasks.

GitHub Repository: https://github.com/priyanshudubey3008/Time-Management-and-Task-Prioritization-System

The project code is inside the `TimeManagementSystem_Complete` folder. A shorter copy of this README is also available inside that folder.

## Project Modules

1. Java Swing Desktop Application
2. Java Servlet-based Web Application

## Technologies Used

- Java 17
- Java Swing
- Jakarta Servlet API
- MySQL 8+
- JDBC
- Maven
- Apache Tomcat 10.1
- BCrypt Password Hashing
- HTML and CSS
- JUnit 5

## Features

### User Features

- User registration and login
- Secure password hashing using BCrypt
- Task creation, updating and deletion
- Task priority and deadline management
- Task status management (PENDING, IN_PROGRESS, COMPLETED)
- Time tracking and timer functionality
- Category-based task organization

### Admin Features

- Separate Admin Dashboard
- List of registered users
- Category management
- Prioritization rules (configured in the desktop app, shown on the web dashboard)
- Dashboard statistics and task status graph

## Requirements

- JDK 17 or later
- Maven 3.9 or later
- MySQL Server 8.0 running on `localhost:3306`
- Apache Tomcat 10.1 (for the web application)

## Database Configuration

The application connects to MySQL as user `root`. If your MySQL root user has a password, set the `DB_PASSWORD` environment variable before running:

- Windows (PowerShell): `$env:DB_PASSWORD="your_password"`
- Linux / macOS: `export DB_PASSWORD="your_password"`

No manual SQL is needed. On first start the application creates the `time_management` database and all tables from `src/main/resources/schema.sql` and creates the default accounts. (`database/schema.sql` is provided only for manual setup.)

For the web application, set `DB_PASSWORD` in the same terminal in which you start Tomcat.

## Build and Run

Clone the repository and open the project folder in the terminal:

```
git clone https://github.com/priyanshudubey3008/Time-Management-and-Task-Prioritization-System
cd Time-Management-and-Task-Prioritization-System/TimeManagementSystem_Complete
```

Compile the project:

```
mvn clean compile
```

Run tests:

```
mvn test
```

Run the Swing desktop application:

```
mvn exec:java
```

Package the web application:

```
mvn clean package
```

The generated WAR file is available at `TimeManagementSystem_Complete/target/time-management-system-1.0.war`.

Deploy the WAR file to Apache Tomcat 10.1 (copy it into Tomcat's `webapps` folder and start Tomcat).

Web application URL: `http://localhost:8080/time-management-system-1.0/login`

## Default Accounts (demo only)

These accounts are created automatically for demonstration and testing. Change the admin password before any real deployment.

| Role | Email | Password |
|---|---|---|
| Admin | `admin@example.com` | `admin123` |
| User | `user@example.com` | `user123` |

New accounts created through registration are always normal users.

## Web Application Components

| Servlet | Route | Purpose |
|---|---|---|
| LoginServlet | `/login` | User login and session start |
| RegisterServlet | `/register` | User registration |
| TaskDashboardServlet | `/dashboard` | User tasks, status updates, time tracking |
| AdminDashboardServlet | `/admin` | Admin dashboard (ADMIN role only) |
| LogoutServlet | `/logout` | Ends the session |
| AppInitListener | - | Creates the database on application start |
| WebUtil | - | HTML escaping, page layout, validation, CSRF check |

## Project Structure

```
Time-Management-and-Task-Prioritization-System/
├── README.md
└── TimeManagementSystem_Complete/
    ├── pom.xml
    ├── database/schema.sql              # manual database setup script
    └── src/
        ├── main/
        │   ├── resources/schema.sql     # schema used by the initializer
        │   └── java/com/timemanager/
        │       ├── Main.java            # Swing entry point
        │       ├── DatabaseConnection.java
        │       ├── DatabaseInitializer.java
        │       ├── dao/                 # JDBC data access classes
        │       ├── model/               # entity classes
        │       ├── service/             # business logic
        │       ├── gui/                 # Swing screens
        │       ├── web/                 # servlets
        │       ├── util/                # Session, TimeFormatter
        │       └── exception/           # custom exceptions
        └── test/java/com/timemanager/   # JUnit 5 tests
```

## Database Design

| Table | Purpose |
|---|---|
| `users` | Accounts with role ADMIN or USER (BCrypt password hash) |
| `categories` | Task categories managed by the admin |
| `prioritization_rules` | Importance and deadline weights |
| `tasks` | User tasks linked to `users` and `categories` |
| `time_logs` | Start and end time entries for each task |

## Security

- Passwords are stored as BCrypt hashes.
- Registration always creates USER accounts.
- Task updates and deletes are restricted to the owning user.
- The web application uses sessions, CSRF tokens, output escaping and `PreparedStatement` queries.

## Testing

JUnit 5 test classes include:

- PriorityServiceTest
- SynchronizedTimeTrackerTest
- WebUtilTest

Run them with `mvn test`. Manual testing covers registration, login, task operations, time tracking and admin functionality.

## GUVI Review 2 Improvements

- Added Servlet-based web application functionality.
- Added separate user and admin dashboards.
- Improved task management and prioritization.
- Added time tracking functionality.
- Added admin management features and performance graph.
- Added JUnit 5 test cases.
- Improved code organization and security.

## Future Scope

- Email notifications
- Advanced reports
- Improved dashboard analytics
- Additional task management features

## Conclusion

The project combines Java Swing and Java Servlet technologies to provide desktop and web-based task management with prioritization, time tracking and administrative functionality.
