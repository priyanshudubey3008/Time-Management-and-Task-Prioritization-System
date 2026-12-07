
package com.timemanager.dao;

import com.timemanager.DatabaseConnection;
import com.timemanager.model.Task;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access class for tasks; updates and deletes are restricted to the owning user.
 */
public class TaskDAO implements Repository<Task, Integer> {

    public int add(Task t) throws SQLException {

        String sql =
                "INSERT INTO tasks(user_id,task_name,description,deadline,importance,category_id,status,priority_score) " +
                "VALUES(?,?,?,?,?,?,?,?)";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps =
                     c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, t.getUserId());
            ps.setString(2, t.getTaskName());
            ps.setString(3, t.getDescription());
            ps.setDate(4, Date.valueOf(t.getDeadline()));
            ps.setString(5, t.getImportance());

            if (t.getCategoryId() == null) {
                ps.setNull(6, Types.INTEGER);
            } else {
                ps.setInt(6, t.getCategoryId());
            }

            ps.setString(7, t.getStatus());
            ps.setDouble(8, t.getPriorityScore());

            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();

            return keys.next() ? keys.getInt(1) : 0;
        }
    }


    public List<Task> findByUser(int userId) throws SQLException {

        List<Task> list = new ArrayList<>();

        String sql =
                "SELECT * FROM tasks " +
                "WHERE user_id=? " +
                "ORDER BY priority_score DESC, deadline";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(map(rs));
            }
        }

        return list;
    }

    public boolean updateStatus(
            int taskId,
            int userId,
            String status) throws SQLException {

        String sql =
                "UPDATE tasks SET status=? " +
                "WHERE task_id=? AND user_id=?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, taskId);
            ps.setInt(3, userId);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePriorityScore(
            int taskId,
            int userId,
            double score) throws SQLException {

        String sql =
                "UPDATE tasks SET priority_score=? " +
                "WHERE task_id=? AND user_id=?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setDouble(1, score);
            ps.setInt(2, taskId);
            ps.setInt(3, userId);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
public boolean delete(Integer id) throws SQLException {
    throw new UnsupportedOperationException(
            "Use delete(taskId, userId) for user-owned tasks."
    );
}
    public boolean delete(
            Integer taskId,
            int userId) throws SQLException {

        String deleteLogs =
                "DELETE FROM time_logs " +
                "WHERE task_id=? " +
                "AND task_id IN " +
                "(SELECT task_id FROM tasks WHERE task_id=? AND user_id=?)";

        String deleteTask =
                "DELETE FROM tasks " +
                "WHERE task_id=? AND user_id=?";

        try (Connection c = DatabaseConnection.getConnection()) {

            boolean oldAutoCommit = c.getAutoCommit();

            c.setAutoCommit(false);

            try {
                try (PreparedStatement ps =
                             c.prepareStatement(deleteLogs)) {

                    ps.setInt(1, taskId);
                    ps.setInt(2, taskId);
                    ps.setInt(3, userId);

                    ps.executeUpdate();
                }

                int deleted;
                try (PreparedStatement ps =
                             c.prepareStatement(deleteTask)) {

                    ps.setInt(1, taskId);
                    ps.setInt(2, userId);

                    deleted = ps.executeUpdate();
                }

                c.commit();

                return deleted > 0;

            } catch (SQLException ex) {

                c.rollback();
                throw ex;

            } finally {

                c.setAutoCommit(oldAutoCommit);
            }
        }
    }


    public Task findById(Integer id) throws SQLException {

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps =
                     c.prepareStatement(
                             "SELECT * FROM tasks WHERE task_id=?")) {

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            return rs.next() ? map(rs) : null;
        }
    }


    public List<Task> findAll() throws SQLException {

        List<Task> all = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs =
                     st.executeQuery("SELECT * FROM tasks")) {

            while (rs.next()) {
                all.add(map(rs));
            }
        }

        return all;
    }




public java.util.Map<String, Integer> getTaskStatusCounts() throws SQLException {

    java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();

    String sql =
            "SELECT status, COUNT(*) AS total " +
            "FROM tasks GROUP BY status";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        counts.put("PENDING", 0);
        counts.put("IN_PROGRESS", 0);
        counts.put("COMPLETED", 0);

        while (rs.next()) {
            String status = rs.getString("status");
            int total = rs.getInt("total");

            if (counts.containsKey(status)) {
                counts.put(status, total);
            }
        }
    }

    return counts;
}



    private Task map(ResultSet rs) throws SQLException {

        return new Task(
                rs.getInt("task_id"),
                rs.getInt("user_id"),
                rs.getString("task_name"),
                rs.getString("description"),
                rs.getDate("deadline").toLocalDate(),
                rs.getString("importance"),
                (Integer) rs.getObject("category_id"),
                rs.getString("status"),
                rs.getDouble("priority_score")
        );
    }
}
