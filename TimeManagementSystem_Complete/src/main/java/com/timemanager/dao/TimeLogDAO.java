package com.timemanager.dao;

import com.timemanager.DatabaseConnection;
import java.sql.*;
import java.time.LocalDateTime;

/**
 * Data access class for task time logs.
 */
public class TimeLogDAO {

    // Start timer only if task belongs to user
    public int start(int taskId, int userId) throws SQLException {

        String checkSql =
            "SELECT task_id FROM tasks WHERE task_id=? AND user_id=?";

        String activeSql =
            "SELECT log_id FROM time_logs " +
            "WHERE task_id=? AND end_time IS NULL";

        String insertSql =
            "INSERT INTO time_logs(task_id,start_time) VALUES(?,?)";

        try (Connection c = DatabaseConnection.getConnection()) {

            try (PreparedStatement ps = c.prepareStatement(checkSql)) {
                ps.setInt(1, taskId);
                ps.setInt(2, userId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return 0;
                }
            }

            try (PreparedStatement ps = c.prepareStatement(activeSql)) {
                ps.setInt(1, taskId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return 0;
                }
            }

            try (PreparedStatement ps = c.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, taskId);
                ps.setTimestamp(2,
                    Timestamp.valueOf(LocalDateTime.now()));

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    return keys.next() ? keys.getInt(1) : 0;
                }
            }
        }
    }

    // Stop timer only for user's own task
    public boolean stop(int logId, int userId) throws SQLException {

        String sql =
            "UPDATE time_logs SET end_time=?, " +
            "duration_seconds=TIMESTAMPDIFF(SECOND,start_time,?), " +
            "duration_minutes=TIMESTAMPDIFF(MINUTE,start_time,?) " +
            "WHERE log_id=? AND end_time IS NULL " +
            "AND task_id IN (SELECT task_id FROM tasks WHERE user_id=?)";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            Timestamp now = Timestamp.valueOf(LocalDateTime.now());

            ps.setTimestamp(1, now);
            ps.setTimestamp(2, now);
            ps.setTimestamp(3, now);
            ps.setInt(4, logId);
            ps.setInt(5, userId);

            return ps.executeUpdate() > 0;
        }
    }


// Backward compatibility for Swing application
public int start(int taskId) throws SQLException {

    String sql =
        "INSERT INTO time_logs(task_id, start_time) VALUES(?, ?)";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(
             sql, Statement.RETURN_GENERATED_KEYS)) {

        ps.setInt(1, taskId);
        ps.setTimestamp(2,
            Timestamp.valueOf(LocalDateTime.now()));

        ps.executeUpdate();

        try (ResultSet keys = ps.getGeneratedKeys()) {
            return keys.next() ? keys.getInt(1) : 0;
        }
    }
}

// Backward compatibility for Swing application
public void stop(int logId) throws SQLException {

    String sql =
        "UPDATE time_logs SET end_time=?, " +
        "duration_seconds=TIMESTAMPDIFF(SECOND,start_time,?), " +
        "duration_minutes=TIMESTAMPDIFF(MINUTE,start_time,?) " +
        "WHERE log_id=? AND end_time IS NULL";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {

        Timestamp now = Timestamp.valueOf(LocalDateTime.now());

        ps.setTimestamp(1, now);
        ps.setTimestamp(2, now);
        ps.setTimestamp(3, now);
        ps.setInt(4, logId);

        ps.executeUpdate();
    }
}


    // Total time recorded by user
    public long totalSecondsForUser(int userId) throws SQLException {

        String sql =
            "SELECT COALESCE(SUM(tl.duration_seconds),0) " +
            "FROM time_logs tl JOIN tasks t ON tl.task_id=t.task_id " +
            "WHERE t.user_id=?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    // Total time recorded for one task
    public long totalSecondsForTask(int taskId) throws SQLException {

        String sql =
            "SELECT COALESCE(SUM(duration_seconds),0) " +
            "FROM time_logs WHERE task_id=?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, taskId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

public int getActiveLogId(int taskId, int userId) throws SQLException {

    String sql =
        "SELECT tl.log_id FROM time_logs tl " +
        "JOIN tasks t ON tl.task_id=t.task_id " +
        "WHERE tl.task_id=? AND t.user_id=? " +
        "AND tl.end_time IS NULL";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {

        ps.setInt(1, taskId);
        ps.setInt(2, userId);

        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt("log_id") : 0;
        }
    }
}

}
