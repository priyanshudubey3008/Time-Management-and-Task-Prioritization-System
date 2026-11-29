

package com.timemanager.dao;

import com.timemanager.DatabaseConnection;
import com.timemanager.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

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
}
