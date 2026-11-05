package com.studentperformance.dao;

import com.studentperformance.model.Alert;
import com.studentperformance.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Alert entities.
 * Layer: DAO / Pattern: DAO
 */
public class AlertDAO {

    public List<Alert> findAll() {
        List<Alert> list = new ArrayList<Alert>();
        String sql = "SELECT * FROM alerts ORDER BY created_at DESC";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToAlert(rs));
            }
        } catch (SQLException e) {
            System.err.println("AlertDAO.findAll error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public List<Alert> findByStudentId(int studentId) {
        List<Alert> list = new ArrayList<Alert>();
        String sql = "SELECT * FROM alerts WHERE student_id = ? ORDER BY created_at DESC";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToAlert(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("AlertDAO.findByStudentId error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public List<Alert> findUnreadByStudentId(int studentId) {
        List<Alert> list = new ArrayList<Alert>();
        String sql = "SELECT * FROM alerts WHERE student_id = ? AND is_read = 0 ORDER BY created_at DESC";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToAlert(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("AlertDAO.findUnreadByStudentId error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public void save(Alert alert) {
        String sql = "INSERT INTO alerts (student_id, course_id, level, message, created_at, is_read) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, alert.getStudentId());
            stmt.setInt(2, alert.getCourseId());
            stmt.setString(3, alert.getLevel());
            stmt.setString(4, alert.getMessage());
            stmt.setString(5, alert.getCreatedAt());
            stmt.setInt(6, alert.isRead() ? 1 : 0);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    alert.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("AlertDAO.save error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void markAsRead(int id) {
        String sql = "UPDATE alerts SET is_read = 1 WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("AlertDAO.markAsRead error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) AS total FROM alerts";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("AlertDAO.countAll error: " + e.getMessage());
        }
        return 0;
    }

    private Alert mapRowToAlert(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int studentId = rs.getInt("student_id");
        int courseId = rs.getInt("course_id");
        String level = rs.getString("level");
        String message = rs.getString("message");
        String createdAt = rs.getString("created_at");
        boolean isRead = rs.getInt("is_read") == 1;
        return new Alert(id, studentId, courseId, level, message, createdAt, isRead);
    }
}
