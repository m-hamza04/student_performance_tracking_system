package com.studentperformance.dao;

import com.studentperformance.model.Teacher;
import com.studentperformance.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Teacher entities.
 * Layer: DAO / Pattern: DAO
 */
public class TeacherDAO {

    public Teacher findById(int userId) {
        String sql = "SELECT u.id, u.name, u.email, u.password_hash, t.department " +
                     "FROM users u " +
                     "JOIN teachers t ON u.id = t.user_id " +
                     "WHERE u.id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToTeacher(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("TeacherDAO.findById error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public List<Teacher> findAll() {
        List<Teacher> list = new ArrayList<Teacher>();
        String sql = "SELECT u.id, u.name, u.email, u.password_hash, t.department " +
                     "FROM users u " +
                     "JOIN teachers t ON u.id = t.user_id " +
                     "ORDER BY u.name ASC";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToTeacher(rs));
            }
        } catch (SQLException e) {
            System.err.println("TeacherDAO.findAll error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public void save(Teacher teacher) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String userSql = "INSERT INTO users (name, email, password_hash, role) VALUES (?, ?, ?, 'TEACHER')";
        String teacherSql = "INSERT INTO teachers (user_id, department) VALUES (?, ?)";

        try {
            conn.setAutoCommit(false);
            try (PreparedStatement uStmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                uStmt.setString(1, teacher.getName());
                uStmt.setString(2, teacher.getEmail());
                uStmt.setString(3, teacher.getPasswordHash());
                uStmt.executeUpdate();

                int generatedId = 0;
                try (ResultSet keys = uStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getInt(1);
                        teacher.setId(generatedId);
                    }
                }

                try (PreparedStatement tStmt = conn.prepareStatement(teacherSql)) {
                    tStmt.setInt(1, generatedId);
                    tStmt.setString(2, teacher.getDepartment());
                    tStmt.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("TeacherDAO.save error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void update(Teacher teacher) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String userSql = "UPDATE users SET name = ?, email = ? WHERE id = ?";
        String teacherSql = "UPDATE teachers SET department = ? WHERE user_id = ?";

        try {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement uStmt = conn.prepareStatement(userSql)) {
                    uStmt.setString(1, teacher.getName());
                    uStmt.setString(2, teacher.getEmail());
                    uStmt.setInt(3, teacher.getId());
                    uStmt.executeUpdate();
                }

                try (PreparedStatement tStmt = conn.prepareStatement(teacherSql)) {
                    tStmt.setString(1, teacher.getDepartment());
                    tStmt.setInt(2, teacher.getId());
                    tStmt.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("TeacherDAO.update error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void delete(int userId) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String teacherSql = "DELETE FROM teachers WHERE user_id = ?";
        String userSql = "DELETE FROM users WHERE id = ?";

        try {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement tStmt = conn.prepareStatement(teacherSql)) {
                    tStmt.setInt(1, userId);
                    tStmt.executeUpdate();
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
            System.err.println("TeacherDAO.delete error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Teacher mapRowToTeacher(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String passwordHash = rs.getString("password_hash");
        String department = rs.getString("department");

        return new Teacher(id, name, email, passwordHash, department);
    }
}
