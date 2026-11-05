package com.studentperformance.service;

import com.studentperformance.dao.AlertDAO;
import com.studentperformance.dao.CourseDAO;
import com.studentperformance.dao.EnrollmentDAO;
import com.studentperformance.dao.StudentDAO;
import com.studentperformance.model.Alert;
import com.studentperformance.model.Course;
import com.studentperformance.model.Enrollment;
import com.studentperformance.model.Student;
import com.studentperformance.observer.AlertManager;
import com.studentperformance.observer.StudentAlertObserver;
import com.studentperformance.observer.TeacherAlertObserver;
import com.studentperformance.strategy.AttendanceWarningStrategy;
import com.studentperformance.strategy.LowMarksWarningStrategy;
import com.studentperformance.strategy.MarksDeclineWarningStrategy;
import com.studentperformance.strategy.WarningStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * Service orchestrating early warning detection strategies and notifying observers.
 * Layer: Service / Pattern: Strategy & Observer Coordinator
 */
public class WarningService {

    private final List<WarningStrategy> strategies;
    private final AlertDAO alertDAO;
    private final AlertManager alertManager;
    private final CourseDAO courseDAO;
    private final StudentDAO studentDAO;
    private final EnrollmentDAO enrollmentDAO;

    public WarningService() {
        this.strategies = new ArrayList<WarningStrategy>();
        this.strategies.add(new AttendanceWarningStrategy());
        this.strategies.add(new LowMarksWarningStrategy());
        this.strategies.add(new MarksDeclineWarningStrategy());

        this.alertDAO = new AlertDAO();
        this.courseDAO = new CourseDAO();
        this.studentDAO = new StudentDAO();
        this.enrollmentDAO = new EnrollmentDAO();

        this.alertManager = new AlertManager();
        this.alertManager.addObserver(new TeacherAlertObserver());
        this.alertManager.addObserver(new StudentAlertObserver());
    }

    public List<Alert> checkStudentWarnings(Student student, Course course) {
        List<Alert> generatedAlerts = new ArrayList<Alert>();
        if (student == null || course == null) {
            return generatedAlerts;
        }

        for (WarningStrategy strategy : strategies) {
            Alert alert = strategy.check(student, course);
            if (alert != null) {
                alertDAO.save(alert);
                alertManager.notifyObservers(alert);
                generatedAlerts.add(alert);
            }
        }

        return generatedAlerts;
    }

    public void runAllWarningChecks() {
        List<Course> courses = courseDAO.findAll();
        for (Course course : courses) {
            List<Enrollment> enrollments = enrollmentDAO.findByCourseId(course.getId());
            for (Enrollment enrollment : enrollments) {
                Student student = studentDAO.findById(enrollment.getStudentId());
                if (student != null) {
                    checkStudentWarnings(student, course);
                }
            }
        }
    }

    public AlertManager getAlertManager() {
        return alertManager;
    }

    public List<Alert> getAllAlerts() {
        return alertDAO.findAll();
    }

    public List<Alert> getAlertsForStudent(int studentId) {
        return alertDAO.findByStudentId(studentId);
    }

    public void markAlertAsRead(int alertId) {
        alertDAO.markAsRead(alertId);
    }
}
