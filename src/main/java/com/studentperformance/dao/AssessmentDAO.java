package com.studentperformance.dao;

import com.studentperformance.model.Assessment;
import com.studentperformance.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Assessment entities.
 * Layer: DAO / Pattern: DAO
 */
public class AssessmentDAO {

    public Assessment findById(int id) {
        String sql = "SELECT * FROM assessments WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToAssessment(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("AssessmentDAO.findById error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public List<Assessment> findByCourseId(int courseId) {
        List<Assessment> list = new ArrayList<Assessment>();
        String sql = "SELECT * FROM assessments WHERE course_id = ? ORDER BY id ASC";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToAssessment(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("AssessmentDAO.findByCourseId error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public void save(Assessment assessment) {
        String sql = "INSERT INTO assessments (course_id, title, type, total_marks, weight_percent) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, assessment.getCourseId());
            stmt.setString(2, assessment.getTitle());
            stmt.setString(3, assessment.getType());
            stmt.setDouble(4, assessment.getTotalMarks());
            stmt.setDouble(5, assessment.getWeightPercent());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    assessment.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("AssessmentDAO.save error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void update(Assessment assessment) {
        String sql = "UPDATE assessments SET title = ?, type = ?, total_marks = ?, weight_percent = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, assessment.getTitle());
            stmt.setString(2, assessment.getType());
            stmt.setDouble(3, assessment.getTotalMarks());
            stmt.setDouble(4, assessment.getWeightPercent());
            stmt.setInt(5, assessment.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("AssessmentDAO.update error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM assessments WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("AssessmentDAO.delete error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Assessment mapRowToAssessment(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int courseId = rs.getInt("course_id");
        String title = rs.getString("title");
        String type = rs.getString("type");
        double totalMarks = rs.getDouble("total_marks");
        double weightPercent = rs.getDouble("weight_percent");
        return new Assessment(id, courseId, title, type, totalMarks, weightPercent);
    }
}
