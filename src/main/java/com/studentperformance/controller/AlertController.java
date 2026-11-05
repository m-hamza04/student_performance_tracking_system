package com.studentperformance.controller;

import com.studentperformance.model.Alert;
import com.studentperformance.model.Course;
import com.studentperformance.model.Student;
import com.studentperformance.model.User;
import com.studentperformance.service.CourseService;
import com.studentperformance.service.StudentService;
import com.studentperformance.service.WarningService;
import com.studentperformance.util.SceneNavigator;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.util.List;

/**
 * Controller for inspecting and managing early warning alerts.
 * Layer: Controller
 */
public class AlertController {

    @FXML
    private TableView<Alert> alertTable;

    @FXML
    private TableColumn<Alert, String> levelColumn;

    @FXML
    private TableColumn<Alert, String> studentColumn;

    @FXML
    private TableColumn<Alert, String> courseColumn;

    @FXML
    private TableColumn<Alert, String> messageColumn;

    @FXML
    private TableColumn<Alert, String> dateColumn;

    @FXML
    private TableColumn<Alert, String> readColumn;

    @FXML
    private Label statusLabel;

    private final WarningService warningService;
    private final StudentService studentService;
    private final CourseService courseService;

    private final ObservableList<Alert> alertList;

    public AlertController() {
        this.warningService = new WarningService();
        this.studentService = new StudentService();
        this.courseService = new CourseService();
        this.alertList = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        levelColumn.setCellValueFactory(new PropertyValueFactory<Alert, String>("level"));
        messageColumn.setCellValueFactory(new PropertyValueFactory<Alert, String>("message"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<Alert, String>("createdAt"));

        studentColumn.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Alert, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Alert, String> param) {
                if (param.getValue() != null) {
                    Student student = studentService.getStudentById(param.getValue().getStudentId());
                    if (student != null) {
                        return new SimpleStringProperty(student.getName() + " (" + student.getRollNumber() + ")");
                    }
                }
                return new SimpleStringProperty("Student #" + param.getValue().getStudentId());
            }
        });

        courseColumn.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Alert, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Alert, String> param) {
                if (param.getValue() != null) {
                    Course course = courseService.getCourseById(param.getValue().getCourseId());
                    if (course != null) {
                        return new SimpleStringProperty(course.getCode());
                    }
                }
                return new SimpleStringProperty("Course #" + param.getValue().getCourseId());
            }
        });

        readColumn.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Alert, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Alert, String> param) {
                if (param.getValue() != null) {
                    return new SimpleStringProperty(param.getValue().isRead() ? "Read" : "Unread");
                }
                return new SimpleStringProperty("");
            }
        });

        levelColumn.setCellFactory(new Callback<TableColumn<Alert, String>, TableCell<Alert, String>>() {
            @Override
            public TableCell<Alert, String> call(TableColumn<Alert, String> param) {
                return new TableCell<Alert, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        getStyleClass().removeAll("alert-critical", "alert-warning", "alert-at-risk", "alert-alert");
                        if (empty || item == null) {
                            setText(null);
                        } else {
                            setText(item);
                            if ("CRITICAL".equalsIgnoreCase(item)) {
                                getStyleClass().add("alert-critical");
                            } else if ("WARNING".equalsIgnoreCase(item)) {
                                getStyleClass().add("alert-warning");
                            } else if ("AT_RISK".equalsIgnoreCase(item)) {
                                getStyleClass().add("alert-at-risk");
                            } else if ("ALERT".equalsIgnoreCase(item)) {
                                getStyleClass().add("alert-alert");
                            }
                        }
                    }
                };
            }
        });

        loadAlerts();
    }

    private void loadAlerts() {
        alertList.clear();
        User currentUser = SceneNavigator.getLoggedInUser();
        List<Alert> alerts;

        if (currentUser != null && "STUDENT".equalsIgnoreCase(currentUser.getRole())) {
            alerts = warningService.getAlertsForStudent(currentUser.getId());
        } else {
            alerts = warningService.getAllAlerts();
        }

        for (Alert a : alerts) {
            alertList.add(a);
        }
        alertTable.setItems(alertList);
    }

    @FXML
    private void handleRunWarningCheck() {
        warningService.runAllWarningChecks();
        loadAlerts();
        if (statusLabel != null) {
            statusLabel.setText("Scan completed. " + alertList.size() + " total alerts recorded.");
        }
    }

    @FXML
    private void handleMarkAsRead() {
        Alert selected = alertTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            warningService.markAlertAsRead(selected.getId());
            selected.setRead(true);
            alertTable.refresh();
            if (statusLabel != null) {
                statusLabel.setText("Alert #" + selected.getId() + " marked as read.");
            }
        }
    }

    @FXML
    private void handleRefresh() {
        loadAlerts();
        if (statusLabel != null) {
            statusLabel.setText("Alert list refreshed.");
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
    private void handleAttendance() { if (checkRoleAllowed("ADMIN", "TEACHER")) SceneNavigator.switchTo("fxml/attendance.fxml"); }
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
}
