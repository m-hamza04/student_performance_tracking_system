package com.studentperformance.controller;

import com.studentperformance.model.Student;
import com.studentperformance.model.User;
import com.studentperformance.service.StudentService;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller managing student records and details.
 * Layer: Controller
 */
public class StudentController {

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Student> studentTable;

    @FXML
    private TableColumn<Student, Integer> idColumn;

    @FXML
    private TableColumn<Student, String> rollNumberColumn;

    @FXML
    private TableColumn<Student, String> nameColumn;

    @FXML
    private TableColumn<Student, String> emailColumn;

    @FXML
    private TableColumn<Student, String> departmentColumn;

    @FXML
    private TableColumn<Student, Integer> semesterColumn;

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField rollNumberField;

    @FXML
    private TextField departmentField;

    @FXML
    private TextField semesterField;

    private final StudentService studentService;
    private final ObservableList<Student> studentList;

    public StudentController() {
        this.studentService = new StudentService();
        this.studentList = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<Student, Integer>("id"));
        rollNumberColumn.setCellValueFactory(new PropertyValueFactory<Student, String>("rollNumber"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<Student, String>("name"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<Student, String>("email"));
        departmentColumn.setCellValueFactory(new PropertyValueFactory<Student, String>("department"));
        semesterColumn.setCellValueFactory(new PropertyValueFactory<Student, Integer>("semester"));

        loadStudents();

        studentTable.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Student>() {
            @Override
            public void changed(ObservableValue<? extends Student> observable, Student oldValue, Student newValue) {
                if (newValue != null) {
                    nameField.setText(newValue.getName());
                    emailField.setText(newValue.getEmail());
                    rollNumberField.setText(newValue.getRollNumber());
                    departmentField.setText(newValue.getDepartment());
                    semesterField.setText(String.valueOf(newValue.getSemester()));
                    passwordField.setText("");
                }
            }
        });
    }

    private void loadStudents() {
        studentList.clear();
        List<Student> all = studentService.getAllStudents();
        for (Student s : all) {
            studentList.add(s);
        }
        studentTable.setItems(studentList);
    }

    @FXML
    private void handleAdd() {
        String name = nameField.getText() != null ? nameField.getText().trim() : "";
        String email = emailField.getText() != null ? emailField.getText().trim() : "";
        String rollNumber = rollNumberField.getText() != null ? rollNumberField.getText().trim() : "";
        String department = departmentField.getText() != null ? departmentField.getText().trim() : "";
        String semesterStr = semesterField.getText() != null ? semesterField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText().trim() : "";

        if (name.isEmpty() || email.isEmpty() || rollNumber.isEmpty() || department.isEmpty() || semesterStr.isEmpty()) {
            showAlert(AlertType.ERROR, "Validation Error", "Please fill in all mandatory fields.");
            return;
        }

        int semester = 1;
        try {
            semester = Integer.parseInt(semesterStr);
        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Validation Error", "Semester must be a valid integer.");
            return;
        }

        Student student = new Student(0, name, email, password, rollNumber, department, semester);
        studentService.addStudent(student);
        loadStudents();
        handleClear();
        showAlert(AlertType.INFORMATION, "Success", "Student registered successfully.");
    }

    @FXML
    private void handleUpdate() {
        Student selected = studentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a student from the table to update.");
            return;
        }

        String name = nameField.getText() != null ? nameField.getText().trim() : "";
        String email = emailField.getText() != null ? emailField.getText().trim() : "";
        String rollNumber = rollNumberField.getText() != null ? rollNumberField.getText().trim() : "";
        String department = departmentField.getText() != null ? departmentField.getText().trim() : "";
        String semesterStr = semesterField.getText() != null ? semesterField.getText().trim() : "";

        if (name.isEmpty() || email.isEmpty() || rollNumber.isEmpty() || department.isEmpty() || semesterStr.isEmpty()) {
            showAlert(AlertType.ERROR, "Validation Error", "Fields cannot be empty.");
            return;
        }

        int semester;
        try {
            semester = Integer.parseInt(semesterStr);
        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Validation Error", "Semester must be an integer.");
            return;
        }

        selected.setName(name);
        selected.setEmail(email);
        selected.setRollNumber(rollNumber);
        selected.setDepartment(department);
        selected.setSemester(semester);

        studentService.updateStudent(selected);
        loadStudents();
        showAlert(AlertType.INFORMATION, "Success", "Student updated successfully.");
    }

    @FXML
    private void handleDelete() {
        Student selected = studentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a student from the table to delete.");
            return;
        }

        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Delete Student");
        confirm.setContentText("Are you sure you want to permanently delete " + selected.getName() + "?");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            studentService.deleteStudent(selected.getId());
            loadStudents();
            handleClear();
            showAlert(AlertType.INFORMATION, "Success", "Student deleted successfully.");
        }
    }

    @FXML
    private void handleClear() {
        nameField.setText("");
        emailField.setText("");
        rollNumberField.setText("");
        departmentField.setText("");
        semesterField.setText("");
        passwordField.setText("");
        searchField.setText("");
        studentTable.getSelectionModel().clearSelection();
        loadStudents();
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText() != null ? searchField.getText().trim().toLowerCase() : "";
        if (query.isEmpty()) {
            loadStudents();
            return;
        }

        List<Student> all = studentService.getAllStudents();
        List<Student> filtered = new ArrayList<Student>();
        for (Student s : all) {
            if (s.getName().toLowerCase().contains(query) || s.getRollNumber().toLowerCase().contains(query)) {
                filtered.add(s);
            }
        }

        studentList.clear();
        for (Student s : filtered) {
            studentList.add(s);
        }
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
        showAlert(AlertType.WARNING, "Access Denied", "Your role is not authorized for this action.");
        return false;
    }

    @FXML
    private void handleDashboard() { SceneNavigator.switchTo("fxml/dashboard.fxml"); }
    @FXML
    private void handleStudents() { SceneNavigator.switchTo("fxml/students.fxml"); }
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
