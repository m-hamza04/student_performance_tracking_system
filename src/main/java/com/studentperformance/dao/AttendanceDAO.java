package com.studentperformance.dao;

import com.studentperformance.model.Attendance;
import com.studentperformance.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Attendance entities.
 * Layer: DAO / Pattern: DAO
 */
public class AttendanceDAO {

    public List<Attendance> findByEnrollmentId(int enrollmentId) {
        List<Attendance> list = new ArrayList<Attendance>();
        String sql = "SELECT * FROM attendance WHERE enrollment_id = ? ORDER BY class_date ASC";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("AttendanceDAO.findByEnrollmentId error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public Attendance findByEnrollmentIdAndDate(int enrollmentId, String date) {
        String sql = "SELECT * FROM attendance WHERE enrollment_id = ? AND class_date = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            stmt.setString(2, date);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToAttendance(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("AttendanceDAO.findByEnrollmentIdAndDate error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public void save(Attendance attendance) {
        String sql = "INSERT INTO attendance (enrollment_id, class_date, status) VALUES (?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, attendance.getEnrollmentId());
            stmt.setString(2, attendance.getClassDate());
            stmt.setString(3, attendance.getStatus());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    attendance.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("AttendanceDAO.save error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void update(Attendance attendance) {
        String sql = "UPDATE attendance SET status = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, attendance.getStatus());
            stmt.setInt(2, attendance.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("AttendanceDAO.update error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public int countByEnrollmentIdAndStatus(int enrollmentId, String status) {
        String sql = "SELECT COUNT(*) AS total FROM attendance WHERE enrollment_id = ? AND status = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            stmt.setString(2, status);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        } catch (SQLException e) {
            System.err.println("AttendanceDAO.countByEnrollmentIdAndStatus error: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    public int countByEnrollmentId(int enrollmentId) {
        String sql = "SELECT COUNT(*) AS total FROM attendance WHERE enrollment_id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        } catch (SQLException e) {
            System.err.println("AttendanceDAO.countByEnrollmentId error: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    private Attendance mapRowToAttendance(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int enrollmentId = rs.getInt("enrollment_id");
        String classDate = rs.getString("class_date");
        String status = rs.getString("status");
        return new Attendance(id, enrollmentId, classDate, status);
    }
}
