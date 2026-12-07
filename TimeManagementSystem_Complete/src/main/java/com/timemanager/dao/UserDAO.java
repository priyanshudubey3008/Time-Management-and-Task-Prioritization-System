

package com.timemanager.dao;

import com.timemanager.DatabaseConnection;
import com.timemanager.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

/**
 * Data access class for users; passwords are stored and verified with BCrypt.
 */
public class UserDAO {

    public User login(String email, String password) throws SQLException {

        String sql = "SELECT * FROM users WHERE email=?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String hashedPassword = rs.getString("password");

                if (BCrypt.checkpw(password, hashedPassword)) {

                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            hashedPassword,
                            rs.getString("role")
                    );
                }
            }
        }

        return null;
    }
    
    public boolean register(String name, String email,
                            String password, String role) throws SQLException {

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        String sql =
                "INSERT INTO users(name, email, password, role) VALUES(?,?,?,?)";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hashedPassword);
            ps.setString(4, role);

            return ps.executeUpdate() > 0;
        }
        
    }
    public int countUsers() throws SQLException {

    String sql = "SELECT COUNT(*) FROM users";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }
    }

    return 0;
}
public java.util.List<User> findAllUsers() throws SQLException {

    java.util.List<User> users = new java.util.ArrayList<>();

    String sql = "SELECT user_id, name, email, role FROM users ORDER BY user_id";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            users.add(new User(
                    rs.getInt("user_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    "",
                    rs.getString("role")
            ));
        }
    }

    return users;
}
}
