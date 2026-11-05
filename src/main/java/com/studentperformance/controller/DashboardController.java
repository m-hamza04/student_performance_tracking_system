package com.studentperformance.controller;

import com.studentperformance.model.User;
import com.studentperformance.service.CourseService;
import com.studentperformance.service.StudentService;
import com.studentperformance.service.TeacherService;
import com.studentperformance.service.WarningService;
import com.studentperformance.util.SceneNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;

/**
 * Controller for the main dashboard view displaying system statistics.
 * Layer: Controller
 */
public class DashboardController {

    @FXML
    private Label totalStudentsLabel;

    @FXML
    private Label totalCoursesLabel;

    @FXML
    private Label totalTeachersLabel;

    @FXML
    private Label totalAlertsLabel;

    @FXML
    private Label welcomeLabel;

    private final StudentService studentService;
    private final CourseService courseService;
    private final TeacherService teacherService;
    private final WarningService warningService;

    public DashboardController() {
        this.studentService = new StudentService();
        this.courseService = new CourseService();
        this.teacherService = new TeacherService();
        this.warningService = new WarningService();
    }

    @FXML
    public void initialize() {
        User user = SceneNavigator.getLoggedInUser();
        if (user != null && welcomeLabel != null) {
            welcomeLabel.setText("Welcome back, " + user.getName() + " (" + user.getRole() + ")");
        }

        loadDashboardStats();
    }

    private void loadDashboardStats() {
        int studentCount = studentService.getAllStudents().size();
        int courseCount = courseService.getAllCourses().size();
        int teacherCount = teacherService.getAllTeachers().size();
        int alertCount = warningService.getAllAlerts().size();

        if (totalStudentsLabel != null) {
            totalStudentsLabel.setText(String.valueOf(studentCount));
        }
        if (totalCoursesLabel != null) {
            totalCoursesLabel.setText(String.valueOf(courseCount));
        }
        if (totalTeachersLabel != null) {
            totalTeachersLabel.setText(String.valueOf(teacherCount));
        }
        if (totalAlertsLabel != null) {
            totalAlertsLabel.setText(String.valueOf(alertCount));
        }
    }

    private boolean checkRoleAllowed(String... allowedRoles) {
        User user = SceneNavigator.getLoggedInUser();
        if (user == null) {
            return false;
        }
        for (String role : allowedRoles) {
            if (role.equalsIgnoreCase(user.getRole())) {
                return true;
            }
        }
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle("Access Restricted");
        alert.setHeaderText("Permission Denied");
        alert.setContentText("Your role (" + user.getRole() + ") is not authorized to access this section.");
        alert.showAndWait();
        return false;
    }

    @FXML
    private void handleDashboard() {
        SceneNavigator.switchTo("fxml/dashboard.fxml");
    }

    @FXML
    private void handleStudents() {
        if (checkRoleAllowed("ADMIN", "TEACHER")) {
            SceneNavigator.switchTo("fxml/students.fxml");
        }
    }

    @FXML
    private void handleCourses() {
        if (checkRoleAllowed("ADMIN", "TEACHER")) {
            SceneNavigator.switchTo("fxml/courses.fxml");
        }
    }

    @FXML
    private void handleTeachers() {
        if (checkRoleAllowed("ADMIN")) {
            SceneNavigator.switchTo("fxml/teachers.fxml");
        }
    }

    @FXML
    private void handleAttendance() {
        if (checkRoleAllowed("ADMIN", "TEACHER")) {
            SceneNavigator.switchTo("fxml/attendance.fxml");
        }
    }

    @FXML
    private void handleMarks() {
        if (checkRoleAllowed("ADMIN", "TEACHER")) {
            SceneNavigator.switchTo("fxml/marks.fxml");
        }
    }

    @FXML
    private void handleAlerts() {
        SceneNavigator.switchTo("fxml/alerts.fxml");
    }

    @FXML
    private void handleReports() {
        SceneNavigator.switchTo("fxml/reports.fxml");
    }

    @FXML
    private void handleLogout() {
        SceneNavigator.setLoggedInUser(null);
        SceneNavigator.switchTo("fxml/login.fxml");
    }
}
