# Time Management and Task Prioritization System

A Java-based application developed for the GUVI Java Programming Project. The system helps users organize tasks, prioritize work according to importance and deadlines, track time spent on tasks, and provides administrative features.

The project includes two application modules:

- **Java Swing Desktop Application**
- **Java Servlet-based Web Application**

## Project Overview

Managing tasks manually can make it difficult to track deadlines, priorities, and productivity. This application provides a centralized platform where users can manage tasks, monitor time, and organize their work efficiently.

The system also includes an administrator module for managing users, categories, and prioritization rules.

## Technologies Used

- Java 17
- Java Swing
- Jakarta Servlet API
- MySQL 8+
- JDBC
- Maven
- Apache Tomcat 10
- BCrypt Password Hashing
- HTML and CSS
- JUnit 5

## Main Features

### 1. User Features

- User registration and login
- Secure password hashing using BCrypt
- User dashboard
- Create, update, and delete tasks
- Task status management
- Task prioritization
- Deadline-based task organization
- Task timer and time tracking
- Total time spent on tasks
- Category-based task management

### 2. Administrator Features

- Separate administrator login and dashboard
- View registered users
- View task categories
- Manage task categories
- Manage prioritization rules
- View application statistics
- Performance graph and administrative overview

### 3. Java Swing Desktop Application

- Graphical user interface
- Task management
- Database connectivity using JDBC
- Task prioritization
- Time tracking
- Background database operations using SwingWorker

### 4. Web Application

The web module is implemented using Jakarta Servlets and provides browser-based access to the system.

Main web components:

- `LoginServlet`
- `LogoutServlet`
- `RegisterServlet`
- `TaskDashboardServlet`
- `AdminDashboardServlet`
- `AppInitListener`
- `WebUtil`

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
│           └── com/timemanager/
│               ├── service/
│               │   ├── PriorityServiceTest.java
│               │   └── SynchronizedTimeTrackerTest.java
│               └── web/
│                   └── WebUtilTest.java
├── database/
│   └── schema.sql
├── pom.xml
├── .gitignore
└── README.md
```

## Database Configuration

The project uses MySQL as its database.

Before running the application:

1. Install and start MySQL.
2. Configure the database connection.
3. Set the database password using an environment variable.
4. Run the application to initialize the database schema if automatic initialization is enabled.

Set the database password before running the application.

### Windows PowerShell

```powershell
$env:DB_PASSWORD="your_mysql_password"
```

### Linux / macOS

```bash
export DB_PASSWORD="your_mysql_password"
```

Replace `your_mysql_password` with your actual MySQL password.

## Installation and Execution

### 1. Clone the Repository

```bash
git clone https://github.com/priyanshudubey3008/Time-Management-and-Task-Prioritization-System.git
```

### 2. Open the Project Directory

Open the `TimeManagementSystem_Complete` folder in your IDE or terminal.

### 3. Build the Project

```bash
mvn clean package
```

### 4. Run the Swing Application

```bash
mvn exec:java
```

### 5. Run the Web Application

Build the WAR file:

```bash
mvn clean package
```

Deploy the generated WAR file to Apache Tomcat 10.

The generated WAR file is available at:

```text
target/time-management-system-1.0.war
```

After starting Tomcat, open:

```text
http://localhost:8080/time-management-system-1.0/
```

## Testing

Run the automated tests using:

```bash
mvn test
```

The project includes the following JUnit 5 test classes:

- **`PriorityServiceTest`**: Tests task prioritization service functionality.
- **`SynchronizedTimeTrackerTest`**: Tests synchronized time tracking functionality.
- **`WebUtilTest`**: Tests web utility functionality.

Documented manual testing workflows include:

- User registration and login
- User and Admin access
- Task creation and status updates
- Task deletion
- Timer and time tracking
- Administrator dashboard operations
- Web application login and dashboard workflows

Automated test coverage and manual application testing are reported separately.

## Code Quality and Security

- Object-oriented programming principles
- Modular package structure
- Separation of DAO, model, service, GUI, and web layers
- JDBC-based database operations
- Prepared statements for database queries
- BCrypt password hashing
- Session-based user authentication
- Role-based access control
- User-specific task access checks
- Organized exception handling
- Unit testing using JUnit 5

## GUVI Review 2 Improvements

The following enhancements extend the original project for Review 2:

- Added a Jakarta Servlet-based web application.
- Added separate user and administrator dashboards.
- Added web-based registration and login.
- Added task management through the web interface.
- Added administrator management features.
- Improved task prioritization functionality.
- Added synchronized time tracking.
- Added automated JUnit 5 test classes.
- Improved project structure and code organization.
- Updated project documentation.

## GUVI Review 2 Evaluation Areas

### Java GUI Based Project

| Evaluation Criteria | Implementation |
|---|---|
| Servlet Implementation | Web application using Jakarta Servlets |
| Code Quality and Execution | Modular Java code, Maven build, and database integration |
| Innovation / Extra Effort | Task prioritization, time tracking, and administrator features |

### Java Web Based Project

| Evaluation Criteria | Implementation |
|---|---|
| Code Quality and Testing | Organized servlet architecture and JUnit 5 tests |
| Teamwork and Collaboration | Project development and integration |
| Innovation / Extra Effort | User/admin dashboards, task management, and time tracking |

## Individual Contribution

My contribution to the project includes:

- Java application development
- Database connectivity and integration
- Task management functionality
- Task prioritization implementation
- Time tracking functionality
- Web application servlet implementation
- User and administrator dashboard development
- Testing and debugging
- Project documentation and GitHub updates

## Future Scope

- Email notifications for upcoming deadlines
- Advanced productivity analytics
- More detailed task reports
- Improved dashboard visualization
- Additional user management features

## Repository

GitHub Repository:

https://github.com/priyanshudubey3008/Time-Management-and-Task-Prioritization-System

## Conclusion

The Time Management and Task Prioritization System combines task organization, priority management, time tracking, and administrative functionality in a Java-based application. The addition of a servlet-based web module and automated testing improves the project's functionality, accessibility, and maintainability.
