package com.studentperformance.dao;

import com.studentperformance.model.Student;
import com.studentperformance.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Student entities.
 * Layer: DAO / Pattern: DAO
 */
public class StudentDAO {

    public Student findById(int userId) {
        String sql = "SELECT u.id, u.name, u.email, u.password_hash, " +
                     "s.roll_number, s.department, s.semester " +
                     "FROM users u " +
                     "JOIN students s ON u.id = s.user_id " +
                     "WHERE u.id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToStudent(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("StudentDAO.findById error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public List<Student> findAll() {
        List<Student> list = new ArrayList<Student>();
        String sql = "SELECT u.id, u.name, u.email, u.password_hash, " +
                     "s.roll_number, s.department, s.semester " +
                     "FROM users u " +
                     "JOIN students s ON u.id = s.user_id " +
                     "ORDER BY s.roll_number ASC";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToStudent(rs));
            }
        } catch (SQLException e) {
            System.err.println("StudentDAO.findAll error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public List<Student> findByCourseId(int courseId) {
        List<Student> list = new ArrayList<Student>();
        String sql = "SELECT u.id, u.name, u.email, u.password_hash, " +
                     "s.roll_number, s.department, s.semester " +
                     "FROM users u " +
                     "JOIN students s ON u.id = s.user_id " +
                     "JOIN enrollments e ON s.user_id = e.student_id " +
                     "WHERE e.course_id = ? " +
                     "ORDER BY s.roll_number ASC";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToStudent(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("StudentDAO.findByCourseId error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public void save(Student student) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String userSql = "INSERT INTO users (name, email, password_hash, role) VALUES (?, ?, ?, 'STUDENT')";
        String studentSql = "INSERT INTO students (user_id, roll_number, department, semester) VALUES (?, ?, ?, ?)";

        try {
            conn.setAutoCommit(false);
            try (PreparedStatement uStmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                uStmt.setString(1, student.getName());
                uStmt.setString(2, student.getEmail());
                uStmt.setString(3, student.getPasswordHash());
                uStmt.executeUpdate();

                int generatedId = 0;
                try (ResultSet keys = uStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getInt(1);
                        student.setId(generatedId);
                    }
                }

                try (PreparedStatement sStmt = conn.prepareStatement(studentSql)) {
                    sStmt.setInt(1, generatedId);
                    sStmt.setString(2, student.getRollNumber());
                    sStmt.setString(3, student.getDepartment());
                    sStmt.setInt(4, student.getSemester());
                    sStmt.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("StudentDAO.save error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void update(Student student) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String userSql = "UPDATE users SET name = ?, email = ? WHERE id = ?";
        String studentSql = "UPDATE students SET roll_number = ?, department = ?, semester = ? WHERE user_id = ?";

        try {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement uStmt = conn.prepareStatement(userSql)) {
                    uStmt.setString(1, student.getName());
                    uStmt.setString(2, student.getEmail());
                    uStmt.setInt(3, student.getId());
                    uStmt.executeUpdate();
                }

                try (PreparedStatement sStmt = conn.prepareStatement(studentSql)) {
                    sStmt.setString(1, student.getRollNumber());
                    sStmt.setString(2, student.getDepartment());
                    sStmt.setInt(3, student.getSemester());
                    sStmt.setInt(4, student.getId());
                    sStmt.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("StudentDAO.update error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void delete(int userId) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String studentSql = "DELETE FROM students WHERE user_id = ?";
        String userSql = "DELETE FROM users WHERE id = ?";

        try {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement sStmt = conn.prepareStatement(studentSql)) {
                    sStmt.setInt(1, userId);
                    sStmt.executeUpdate();
                }

                try (PreparedStatement uStmt = conn.prepareStatement(userSql)) {
                    uStmt.setInt(1, userId);
                    uStmt.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("StudentDAO.delete error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Student mapRowToStudent(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String passwordHash = rs.getString("password_hash");
        String rollNumber = rs.getString("roll_number");
        String department = rs.getString("department");
        int semester = rs.getInt("semester");

        return new Student(id, name, email, passwordHash, rollNumber, department, semester);
    }
}
