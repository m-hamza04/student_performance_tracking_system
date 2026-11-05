package com.studentperformance.controller;

import com.studentperformance.model.Teacher;
import com.studentperformance.model.User;
import com.studentperformance.service.TeacherService;
import com.studentperformance.util.SceneNavigator;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Optional;

/**
 * Controller for managing instructor records.
 * Layer: Controller
 */
public class TeacherController {

    @FXML
    private TableView<Teacher> teacherTable;

    @FXML
    private TableColumn<Teacher, Integer> idColumn;

    @FXML
    private TableColumn<Teacher, String> nameColumn;

    @FXML
    private TableColumn<Teacher, String> emailColumn;

    @FXML
    private TableColumn<Teacher, String> departmentColumn;

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField departmentField;

    private final TeacherService teacherService;
    private final ObservableList<Teacher> teacherList;

    public TeacherController() {
        this.teacherService = new TeacherService();
        this.teacherList = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<Teacher, Integer>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<Teacher, String>("name"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<Teacher, String>("email"));
        departmentColumn.setCellValueFactory(new PropertyValueFactory<Teacher, String>("department"));

        loadTeachers();

        teacherTable.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Teacher>() {
            @Override
            public void changed(ObservableValue<? extends Teacher> observable, Teacher oldValue, Teacher newValue) {
                if (newValue != null) {
                    nameField.setText(newValue.getName());
                    emailField.setText(newValue.getEmail());
                    departmentField.setText(newValue.getDepartment());
                    passwordField.setText("");
                }
            }
        });
    }

    private void loadTeachers() {
        teacherList.clear();
        List<Teacher> all = teacherService.getAllTeachers();
        for (Teacher t : all) {
            teacherList.add(t);
        }
        teacherTable.setItems(teacherList);
    }

    @FXML
    private void handleAdd() {
        String name = nameField.getText() != null ? nameField.getText().trim() : "";
        String email = emailField.getText() != null ? emailField.getText().trim() : "";
        String dept = departmentField.getText() != null ? departmentField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText().trim() : "";

        if (name.isEmpty() || email.isEmpty() || dept.isEmpty()) {
            showAlert(AlertType.ERROR, "Validation Error", "Name, Email, and Department are required.");
            return;
        }

        Teacher teacher = new Teacher(0, name, email, password, dept);
        teacherService.addTeacher(teacher);
        loadTeachers();
        handleClear();
        showAlert(AlertType.INFORMATION, "Success", "Teacher added successfully.");
    }

    @FXML
    private void handleUpdate() {
        Teacher selected = teacherTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a teacher to update.");
            return;
        }

        String name = nameField.getText() != null ? nameField.getText().trim() : "";
        String email = emailField.getText() != null ? emailField.getText().trim() : "";
        String dept = departmentField.getText() != null ? departmentField.getText().trim() : "";

        if (name.isEmpty() || email.isEmpty() || dept.isEmpty()) {
            showAlert(AlertType.ERROR, "Validation Error", "Fields cannot be blank.");
            return;
        }

        selected.setName(name);
        selected.setEmail(email);
        selected.setDepartment(dept);

        teacherService.updateTeacher(selected);
        loadTeachers();
        showAlert(AlertType.INFORMATION, "Success", "Teacher updated successfully.");
    }

    @FXML
    private void handleDelete() {
        Teacher selected = teacherTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a teacher to delete.");
            return;
        }

        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Delete Teacher");
        confirm.setContentText("Delete teacher " + selected.getName() + "?");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            teacherService.deleteTeacher(selected.getId());
            loadTeachers();
            handleClear();
            showAlert(AlertType.INFORMATION, "Success", "Teacher removed.");
        }
    }

    @FXML
    private void handleClear() {
        nameField.setText("");
        emailField.setText("");
        departmentField.setText("");
        passwordField.setText("");
        teacherTable.getSelectionModel().clearSelection();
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
    private void handleTeachers() { SceneNavigator.switchTo("fxml/teachers.fxml"); }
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
