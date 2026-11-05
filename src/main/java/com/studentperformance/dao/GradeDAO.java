package com.studentperformance.dao;

import com.studentperformance.model.Grade;
import com.studentperformance.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Grade entities.
 * Layer: DAO / Pattern: DAO
 */
public class GradeDAO {

    public List<Grade> findByEnrollmentId(int enrollmentId) {
        List<Grade> list = new ArrayList<Grade>();
        String sql = "SELECT * FROM grades WHERE enrollment_id = ? ORDER BY assessment_id ASC";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToGrade(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("GradeDAO.findByEnrollmentId error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public Grade findByEnrollmentIdAndAssessmentId(int enrollmentId, int assessmentId) {
        String sql = "SELECT * FROM grades WHERE enrollment_id = ? AND assessment_id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            stmt.setInt(2, assessmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToGrade(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("GradeDAO.findByEnrollmentIdAndAssessmentId error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public void save(Grade grade) {
        String sql = "INSERT INTO grades (enrollment_id, assessment_id, obtained_marks) VALUES (?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, grade.getEnrollmentId());
            stmt.setInt(2, grade.getAssessmentId());
            stmt.setDouble(3, grade.getObtainedMarks());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    grade.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("GradeDAO.save error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void update(Grade grade) {
        String sql = "UPDATE grades SET obtained_marks = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, grade.getObtainedMarks());
            stmt.setInt(2, grade.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("GradeDAO.update error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Grade mapRowToGrade(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int enrollmentId = rs.getInt("enrollment_id");
        int assessmentId = rs.getInt("assessment_id");
        double obtainedMarks = rs.getDouble("obtained_marks");
        return new Grade(id, enrollmentId, assessmentId, obtainedMarks);
    }
}
