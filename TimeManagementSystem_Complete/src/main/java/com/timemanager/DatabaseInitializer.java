
package com.timemanager;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.stream.Collectors;

public final class DatabaseInitializer {

    private DatabaseInitializer() {}

    public static void initialize() throws Exception {
        try (Connection connection =
                     DatabaseConnection.getServerConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS time_management"
            );
        }

        try (InputStream input =
                     DatabaseInitializer.class.getResourceAsStream(
                             "/schema.sql")) {

            if (input == null) {
                throw new IllegalStateException(
                        "schema.sql not found in application resources."
                );
            }

            String sql;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(input, StandardCharsets.UTF_8))) {
                sql = reader.lines()
                        .filter(line -> !line.trim().startsWith("--"))
                        .collect(Collectors.joining("\n"));
            }

            try (Connection connection =
                         DatabaseConnection.getConnection();
                 Statement statement = connection.createStatement()) {

                for (String part : sql.split(";")) {
                    String query = part.trim();

                    if (query.isEmpty()
                            || query.matches("(?is)^\\s*USE\\s+time_management\\s*$")
                            || query.matches("(?is)^\\s*CREATE\\s+DATABASE\\b.*")) {
                        continue;
                    }
                    System.out.println("Executing SQL: " + query);
                    statement.execute(query);

                }
            }
        }

        seedDefaultUsers();
    }

    // Default accounts are created from code so passwords are always stored as BCrypt hashes.
    private static void seedDefaultUsers() throws Exception {
        String[][] users = {
                {"System Admin", "admin@example.com", "admin123", "ADMIN"},
                {"Demo User", "user@example.com", "user123", "USER"}
        };

        try (Connection c = DatabaseConnection.getConnection()) {
            for (String[] u : users) {
                String hash = BCrypt.hashpw(u[2], BCrypt.gensalt());

                try (PreparedStatement ins = c.prepareStatement(
                        "INSERT IGNORE INTO users(name,email,password,role) VALUES(?,?,?,?)")) {
                    ins.setString(1, u[0]);
                    ins.setString(2, u[1]);
                    ins.setString(3, hash);
                    ins.setString(4, u[3]);
                    ins.executeUpdate();
                }

                // migrate an old plaintext seed password, if one exists
                try (PreparedStatement upd = c.prepareStatement(
                        "UPDATE users SET password=? WHERE email=? AND password NOT LIKE '$2%'")) {
                    upd.setString(1, hash);
                    upd.setString(2, u[1]);
                    upd.executeUpdate();
                }
            }
        }
    }
}
