package com.timemanager.dao;

import com.timemanager.DatabaseConnection;
import com.timemanager.model.Category;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access class for task categories (JDBC).
 */
public class CategoryDAO {

public List<Category> findAll() throws SQLException {
    List<Category> list = new ArrayList<>();

    String sql = "SELECT category_id, category_name, description "
               + "FROM categories ORDER BY category_name";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            list.add(new Category(
                rs.getInt("category_id"),
                rs.getString("category_name"),
                rs.getString("description")
            ));
        }
    }

    return list;
}

public boolean add(String name, String description) throws SQLException {
    String sql = "INSERT INTO categories(category_name, description) VALUES(?, ?)";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {

        ps.setString(1, name.trim());
        ps.setString(2, description == null ? "" : description.trim());

        try {
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new SQLException(
                    "Category '" + name + "' already exists. Please use a different name."
                );
            }
            throw ex;
        }
    }
}

public boolean update(int id, String name, String description) throws SQLException {
    String sql = "UPDATE categories SET category_name = ?, description = ? WHERE category_id = ?";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {

        ps.setString(1, name.trim());
        ps.setString(2, description == null ? "" : description.trim());
        ps.setInt(3, id);

        try {
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new SQLException(
                    "Category already exists. Please use a different name."
                );
            }
            throw ex;
        }
    }
}

    
public boolean delete(int id) throws SQLException {
    String checkSql = "SELECT COUNT(*) FROM tasks WHERE category_id = ?";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement check = c.prepareStatement(checkSql)) {

        check.setInt(1, id);

        try (ResultSet rs = check.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                throw new SQLException(
                    "Cannot delete category because tasks are assigned to it."
                );
            }
        }

        String deleteSql = "DELETE FROM categories WHERE category_id = ?";

        try (PreparedStatement ps = c.prepareStatement(deleteSql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}

}
