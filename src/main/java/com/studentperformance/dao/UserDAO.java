package com.studentperformance.dao;

import com.studentperformance.factory.UserFactory;
import com.studentperformance.model.Admin;
import com.studentperformance.model.Student;
import com.studentperformance.model.Teacher;
import com.studentperformance.model.User;
import com.studentperformance.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for User entities.
 * Layer: DAO / Pattern: DAO
 */
public class UserDAO {

    public User findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs, conn);
                }
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.findByEmail error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs, conn);
                }
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.findById error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public List<User> findAll() {
        List<User> list = new ArrayList<User>();
        String sql = "SELECT * FROM users ORDER BY name ASC";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                User user = mapRowToUser(rs, conn);
                if (user != null) {
                    list.add(user);
                }
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.findAll error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public void save(User user) {
        String sql = "INSERT INTO users (name, email, password_hash, role) VALUES (?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPasswordHash());
            stmt.setString(4, user.getRole());
            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.save error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void update(User user) {
        String sql = "UPDATE users SET name = ?, email = ?, password_hash = ?, role = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPasswordHash());
            stmt.setString(4, user.getRole());
            stmt.setInt(5, user.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("UserDAO.update error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("UserDAO.delete error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public boolean isTableEmpty() {
        String sql = "SELECT COUNT(*) AS total FROM users";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total") == 0;
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.isTableEmpty error: " + e.getMessage());
        }
        return true;
    }

    private User mapRowToUser(ResultSet rs, Connection conn) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String passwordHash = rs.getString("password_hash");
        String role = rs.getString("role");

        if ("STUDENT".equalsIgnoreCase(role)) {
            String studentSql = "SELECT roll_number, department, semester FROM students WHERE user_id = ?";
            try (PreparedStatement sStmt = conn.prepareStatement(studentSql)) {
                sStmt.setInt(1, id);
                try (ResultSet sRs = sStmt.executeQuery()) {
                    if (sRs.next()) {
                        String rollNumber = sRs.getString("roll_number");
                        String department = sRs.getString("department");
                        int semester = sRs.getInt("semester");
                        return UserFactory.createUser("STUDENT", id, name, email, passwordHash,
                                rollNumber, department, String.valueOf(semester));
                    }
                }
            }
            return new Student(id, name, email, passwordHash, "", "", 1);
        } else if ("TEACHER".equalsIgnoreCase(role)) {
            String teacherSql = "SELECT department FROM teachers WHERE user_id = ?";
            try (PreparedStatement tStmt = conn.prepareStatement(teacherSql)) {
                tStmt.setInt(1, id);
                try (ResultSet tRs = tStmt.executeQuery()) {
                    if (tRs.next()) {
                        String department = tRs.getString("department");
                        return UserFactory.createUser("TEACHER", id, name, email, passwordHash, department);
                    }
                }
            }
            return new Teacher(id, name, email, passwordHash, "");
        } else {
            return new Admin(id, name, email, passwordHash);
        }
    }
}
