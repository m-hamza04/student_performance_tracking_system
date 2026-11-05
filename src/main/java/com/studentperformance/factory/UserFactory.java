package com.studentperformance.factory;

import com.studentperformance.model.Admin;
import com.studentperformance.model.Student;
import com.studentperformance.model.Teacher;
import com.studentperformance.model.User;

/**
 * Factory class for instantiating User objects based on role.
 * Layer: Factory / Pattern: Factory Method
 */
public class UserFactory {

    private UserFactory() {
        // Prevent instantiation
    }

    /**
     * Creates a concrete User object according to the specified role.
     *
     * @param role User role: "STUDENT", "TEACHER", or "ADMIN"
     * @param id User id
     * @param name User full name
     * @param email User email
     * @param passwordHash Hashed password
     * @param extras Optional role-specific attributes:
     *               For STUDENT: [0] = rollNumber, [1] = department, [2] = semester
     *               For TEACHER: [0] = department
     * @return Specific User instance
     */
    public static User createUser(String role, int id, String name, String email, String passwordHash, String... extras) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }

        String normalizedRole = role.trim().toUpperCase();
        if ("STUDENT".equals(normalizedRole)) {
            String rollNumber = (extras.length > 0) ? extras[0] : "";
            String department = (extras.length > 1) ? extras[1] : "";
            int semester = (extras.length > 2 && !extras[2].isEmpty()) ? Integer.parseInt(extras[2]) : 1;
            return new Student(id, name, email, passwordHash, rollNumber, department, semester);
        } else if ("TEACHER".equals(normalizedRole)) {
            String department = (extras.length > 0) ? extras[0] : "";
            return new Teacher(id, name, email, passwordHash, department);
        } else if ("ADMIN".equals(normalizedRole)) {
            return new Admin(id, name, email, passwordHash);
        } else {
            throw new IllegalArgumentException("Unknown role: " + role);
        }
    }
}
