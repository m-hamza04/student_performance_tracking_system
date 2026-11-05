package com.studentperformance.controller;

import com.studentperformance.model.Attendance;
import com.studentperformance.model.Course;
import com.studentperformance.model.Enrollment;
import com.studentperformance.model.Student;
import com.studentperformance.model.User;
import com.studentperformance.service.AttendanceService;
import com.studentperformance.service.CourseService;
import com.studentperformance.service.StudentService;
import com.studentperformance.service.WarningService;
import com.studentperformance.util.SceneNavigator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for taking and recording daily class attendance.
 * Layer: Controller
 */
public class AttendanceController {

    @FXML
    private ComboBox<Course> courseComboBox;

    @FXML
    private DatePicker datePicker;

    @FXML
    private TableView<AttendanceRow> attendanceTable;

    @FXML
    private TableColumn<AttendanceRow, String> rollNumberColumn;

    @FXML
    private TableColumn<AttendanceRow, String> studentNameColumn;

    @FXML
    private TableColumn<AttendanceRow, String> statusColumn;

    private final AttendanceService attendanceService;
    private final CourseService courseService;
    private final StudentService studentService;
    private final WarningService warningService;

    private final ObservableList<AttendanceRow> rowList;

    public AttendanceController() {
        this.attendanceService = new AttendanceService();
        this.courseService = new CourseService();
        this.studentService = new StudentService();
        this.warningService = new WarningService();
        this.rowList = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        rollNumberColumn.setCellValueFactory(new PropertyValueFactory<AttendanceRow, String>("rollNumber"));
        studentNameColumn.setCellValueFactory(new PropertyValueFactory<AttendanceRow, String>("studentName"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<AttendanceRow, String>("status"));

        datePicker.setValue(LocalDate.now());

        List<Course> courses = courseService.getAllCourses();
        courseComboBox.setItems(FXCollections.observableArrayList(courses));
        courseComboBox.setConverter(new StringConverter<Course>() {
            @Override
            public String toString(Course object) {
                return (object != null) ? object.getCode() + " - " + object.getName() : "";
            }

            @Override
            public Course fromString(String string) {
                return null;
            }
        });

        if (!courses.isEmpty()) {
            courseComboBox.setValue(courses.get(0));
            handleLoad();
        }
    }

    @FXML
    private void handleLoad() {
        Course course = courseComboBox.getValue();
        LocalDate date = datePicker.getValue();

        if (course == null || date == null) {
            showAlert(AlertType.WARNING, "Selection Required", "Please choose both a Course and a Date.");
            return;
        }

        String dateStr = date.toString();
        rowList.clear();

        List<Enrollment> enrollments = courseService.getEnrollmentsByCourseId(course.getId());
        for (Enrollment enrollment : enrollments) {
            Student student = studentService.getStudentById(enrollment.getStudentId());
            if (student != null) {
                Attendance existing = attendanceService.getAttendanceByEnrollmentIdAndDate(enrollment.getId(), dateStr);
                String status = (existing != null) ? existing.getStatus() : "PRESENT";
                rowList.add(new AttendanceRow(enrollment.getId(), student.getId(), student.getRollNumber(), student.getName(), status));
            }
        }

        attendanceTable.setItems(rowList);
    }

    @FXML
    private void handleToggleStatus() {
        AttendanceRow selected = attendanceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a student row to toggle status.");
            return;
        }

        if ("PRESENT".equalsIgnoreCase(selected.getStatus())) {
            selected.setStatus("ABSENT");
        } else {
            selected.setStatus("PRESENT");
        }
        attendanceTable.refresh();
    }

    @FXML
    private void handleMarkAllPresent() {
        for (AttendanceRow row : rowList) {
            row.setStatus("PRESENT");
        }
        attendanceTable.refresh();
    }

    @FXML
    private void handleSave() {
        LocalDate date = datePicker.getValue();
        if (date == null) {
            showAlert(AlertType.WARNING, "Date Required", "Please choose a Date.");
            return;
        }

        String dateStr = date.toString();
        for (AttendanceRow row : rowList) {
            Attendance att = new Attendance(0, row.getEnrollmentId(), dateStr, row.getStatus());
            attendanceService.markAttendance(att);
        }

        showAlert(AlertType.INFORMATION, "Attendance Saved", "Attendance saved successfully for " + rowList.size() + " students.");
    }

    @FXML
    private void handleRunWarningCheck() {
        warningService.runAllWarningChecks();
        showAlert(AlertType.INFORMATION, "Early Warning Scan", "Checked all student attendance against warning rules. View the Alerts tab for results.");
    }

    private void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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
        showAlert(AlertType.WARNING, "Access Denied", "Your role is not authorized for this section.");
        return false;
    }

    @FXML
    private void handleDashboard() { SceneNavigator.switchTo("fxml/dashboard.fxml"); }
    @FXML
    private void handleStudents() { if (checkRoleAllowed("ADMIN", "TEACHER")) SceneNavigator.switchTo("fxml/students.fxml"); }
    @FXML
    private void handleCourses() { if (checkRoleAllowed("ADMIN", "TEACHER")) SceneNavigator.switchTo("fxml/courses.fxml"); }
    @FXML
    private void handleTeachers() { if (checkRoleAllowed("ADMIN")) SceneNavigator.switchTo("fxml/teachers.fxml"); }
    @FXML
    private void handleAttendance() { SceneNavigator.switchTo("fxml/attendance.fxml"); }
    @FXML
    private void handleMarks() { if (checkRoleAllowed("ADMIN", "TEACHER")) SceneNavigator.switchTo("fxml/marks.fxml"); }
    @FXML
    private void handleAlerts() { SceneNavigator.switchTo("fxml/alerts.fxml"); }
    @FXML
    private void handleReports() { SceneNavigator.switchTo("fxml/reports.fxml"); }
    @FXML
    private void handleLogout() {
        SceneNavigator.setLoggedInUser(null);
        SceneNavigator.switchTo("fxml/login.fxml");
    }

    /**
     * Helper table row model for attendance display.
     */
    public static class AttendanceRow {
        private final int enrollmentId;
        private final int studentId;
        private final SimpleStringProperty rollNumber;
        private final SimpleStringProperty studentName;
        private final SimpleStringProperty status;

        public AttendanceRow(int enrollmentId, int studentId, String rollNumber, String studentName, String status) {
            this.enrollmentId = enrollmentId;
            this.studentId = studentId;
            this.rollNumber = new SimpleStringProperty(rollNumber);
            this.studentName = new SimpleStringProperty(studentName);
            this.status = new SimpleStringProperty(status);
        }

        public int getEnrollmentId() { return enrollmentId; }
        public int getStudentId() { return studentId; }
        public String getRollNumber() { return rollNumber.get(); }
        public String getStudentName() { return studentName.get(); }
        public String getStatus() { return status.get(); }
        public void setStatus(String value) { this.status.set(value); }
    }
}
