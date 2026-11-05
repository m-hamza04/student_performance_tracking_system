package com.studentperformance.dao;

import com.studentperformance.model.Enrollment;
import com.studentperformance.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Enrollment entities.
 * Layer: DAO / Pattern: DAO
 */
public class EnrollmentDAO {

    public Enrollment findById(int id) {
        String sql = "SELECT * FROM enrollments WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToEnrollment(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("EnrollmentDAO.findById error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public List<Enrollment> findByStudentId(int studentId) {
        List<Enrollment> list = new ArrayList<Enrollment>();
        String sql = "SELECT * FROM enrollments WHERE student_id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("EnrollmentDAO.findByStudentId error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public List<Enrollment> findByCourseId(int courseId) {
        List<Enrollment> list = new ArrayList<Enrollment>();
        String sql = "SELECT * FROM enrollments WHERE course_id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("EnrollmentDAO.findByCourseId error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public Enrollment findByStudentAndCourse(int studentId, int courseId) {
        String sql = "SELECT * FROM enrollments WHERE student_id = ? AND course_id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, courseId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToEnrollment(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("EnrollmentDAO.findByStudentAndCourse error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public void save(Enrollment enrollment) {
        String sql = "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, enrollment.getStudentId());
            stmt.setInt(2, enrollment.getCourseId());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    enrollment.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("EnrollmentDAO.save error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM enrollments WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("EnrollmentDAO.delete error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Enrollment mapRowToEnrollment(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int studentId = rs.getInt("student_id");
        int courseId = rs.getInt("course_id");
        return new Enrollment(id, studentId, courseId);
    }
}
