# Time Management and Task Prioritization System

A Java-based application developed for the GUVI Java Programming Project. It helps users organize tasks, prioritize work according to importance and deadlines, and track time spent on tasks.

## Project Modules

1. **Java Swing Desktop Application**
2. **Java Servlet-based Web Application**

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
- Task status management
- Time tracking and timer functionality
- Category-based task organization

### Admin Features
- Separate Admin Dashboard
- User management
- Category management
- Prioritization rule management
- Dashboard statistics
- Performance graph

## Web Application Components

The web module uses Java Servlets:

- LoginServlet
- LogoutServlet
- RegisterServlet
- TaskDashboardServlet
- AdminDashboardServlet
- AppInitListener
- WebUtil

## Database Configuration

The application uses MySQL.

Configure the database password using the `DB_PASSWORD` environment variable.

## Build and Run

Navigate to this folder in the terminal.

Compile the project:

```bash
mvn clean compile
```

Run tests:

```bash
mvn test
```

Package the application:

```bash
mvn clean package
```

The generated WAR file is available at:

`target/time-management-system-1.0.war`

Deploy the WAR file to Apache Tomcat 10.1.

Web application URL:

`http://localhost:8080/time-management-system-1.0/login`

## Testing

JUnit 5 test classes include:

- PriorityServiceTest
- SynchronizedTimeTrackerTest
- WebUtilTest

Manual testing covers registration, login, task operations, time tracking and admin functionality.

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
