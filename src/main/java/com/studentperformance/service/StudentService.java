package com.studentperformance.service;

import com.studentperformance.dao.EnrollmentDAO;
import com.studentperformance.dao.StudentDAO;
import com.studentperformance.model.Enrollment;
import com.studentperformance.model.Student;
import com.studentperformance.util.PasswordUtil;

import java.util.List;

/**
 * Service managing student records and enrollments.
 * Layer: Service
 */
public class StudentService {

    private final StudentDAO studentDAO;
    private final EnrollmentDAO enrollmentDAO;

    public StudentService() {
        this.studentDAO = new StudentDAO();
        this.enrollmentDAO = new EnrollmentDAO();
    }

    public StudentService(StudentDAO studentDAO, EnrollmentDAO enrollmentDAO) {
        this.studentDAO = studentDAO;
        this.enrollmentDAO = enrollmentDAO;
    }

    public Student getStudentById(int id) {
        return studentDAO.findById(id);
    }

    public List<Student> getAllStudents() {
        return studentDAO.findAll();
    }

    public List<Student> getStudentsByCourseId(int courseId) {
        return studentDAO.findByCourseId(courseId);
    }

    public void addStudent(Student student) {
        if (student == null) {
            return;
        }
        if (student.getPasswordHash() != null && !student.getPasswordHash().isEmpty()) {
            student.setPasswordHash(PasswordUtil.hashPassword(student.getPasswordHash()));
        } else {
            student.setPasswordHash(PasswordUtil.hashPassword("student123"));
        }
        studentDAO.save(student);
    }

    public void updateStudent(Student student) {
        if (student != null) {
            studentDAO.update(student);
        }
    }

    public void deleteStudent(int id) {
        studentDAO.delete(id);
    }

    public void enrollStudent(int studentId, int courseId) {
        Enrollment existing = enrollmentDAO.findByStudentAndCourse(studentId, courseId);
        if (existing == null) {
            Enrollment enrollment = new Enrollment(0, studentId, courseId);
            enrollmentDAO.save(enrollment);
        }
    }

    public void unenrollStudent(int enrollmentId) {
        enrollmentDAO.delete(enrollmentId);
    }

    public List<Enrollment> getEnrollmentsByStudentId(int studentId) {
        return enrollmentDAO.findByStudentId(studentId);
    }

    public Enrollment getEnrollment(int studentId, int courseId) {
        return enrollmentDAO.findByStudentAndCourse(studentId, courseId);
    }
}
