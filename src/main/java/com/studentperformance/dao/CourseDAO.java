package com.studentperformance.dao;

import com.studentperformance.model.Course;
import com.studentperformance.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Course entities.
 * Layer: DAO / Pattern: DAO
 */
public class CourseDAO {

    public Course findById(int id) {
        String sql = "SELECT * FROM courses WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCourse(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("CourseDAO.findById error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public List<Course> findAll() {
        List<Course> list = new ArrayList<Course>();
        String sql = "SELECT * FROM courses ORDER BY code ASC";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToCourse(rs));
            }
        } catch (SQLException e) {
            System.err.println("CourseDAO.findAll error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public List<Course> findByTeacherId(int teacherId) {
        List<Course> list = new ArrayList<Course>();
        String sql = "SELECT * FROM courses WHERE teacher_id = ? ORDER BY code ASC";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teacherId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToCourse(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("CourseDAO.findByTeacherId error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public void save(Course course) {
        String sql = "INSERT INTO courses (code, name, credit_hours, teacher_id) VALUES (?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, course.getCode());
            stmt.setString(2, course.getName());
            stmt.setInt(3, course.getCreditHours());
            stmt.setInt(4, course.getTeacherId());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    course.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("CourseDAO.save error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void update(Course course) {
        String sql = "UPDATE courses SET code = ?, name = ?, credit_hours = ?, teacher_id = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, course.getCode());
            stmt.setString(2, course.getName());
            stmt.setInt(3, course.getCreditHours());
            stmt.setInt(4, course.getTeacherId());
            stmt.setInt(5, course.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("CourseDAO.update error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM courses WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("CourseDAO.delete error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Course mapRowToCourse(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String code = rs.getString("code");
        String name = rs.getString("name");
        int creditHours = rs.getInt("credit_hours");
        int teacherId = rs.getInt("teacher_id");

        return new Course(id, code, name, creditHours, teacherId);
    }
}
