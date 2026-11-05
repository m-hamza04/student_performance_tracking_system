package com.studentperformance.controller;

import com.studentperformance.model.Course;
import com.studentperformance.model.Student;
import com.studentperformance.model.User;
import com.studentperformance.service.CourseService;
import com.studentperformance.service.ReportService;
import com.studentperformance.service.StudentService;
import com.studentperformance.util.CsvExporter;
import com.studentperformance.util.SceneNavigator;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for generating and exporting performance reports.
 * Layer: Controller
 */
public class ReportController {

    @FXML
    private ComboBox<String> reportTypeComboBox;

    @FXML
    private ComboBox<Object> selectionComboBox;

    @FXML
    private TableView<String[]> reportTable;

    private final ReportService reportService;
    private final StudentService studentService;
    private final CourseService courseService;

    private List<String[]> currentReportData;

    public ReportController() {
        this.reportService = new ReportService();
        this.studentService = new StudentService();
        this.courseService = new CourseService();
        this.currentReportData = new ArrayList<String[]>();
    }

    @FXML
    public void initialize() {
        reportTypeComboBox.setItems(FXCollections.observableArrayList("Student Report", "Course Report"));
        reportTypeComboBox.setValue("Student Report");

        setupSelectionConverter();
        populateTargets("Student Report");

        reportTypeComboBox.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                if (newValue != null) {
                    populateTargets(newValue);
                }
            }
        });
    }

    private void setupSelectionConverter() {
        selectionComboBox.setConverter(new StringConverter<Object>() {
            @Override
            public String toString(Object object) {
                if (object instanceof Student) {
                    Student s = (Student) object;
                    return s.getRollNumber() + " - " + s.getName();
                } else if (object instanceof Course) {
                    Course c = (Course) object;
                    return c.getCode() + " - " + c.getName();
                }
                return (object != null) ? object.toString() : "";
            }

            @Override
            public Object fromString(String string) {
                return null;
            }
        });
    }

    private void populateTargets(String reportType) {
        selectionComboBox.getItems().clear();
        User loggedInUser = SceneNavigator.getLoggedInUser();

        if ("Student Report".equalsIgnoreCase(reportType)) {
            if (loggedInUser != null && "STUDENT".equalsIgnoreCase(loggedInUser.getRole())) {
                Student self = studentService.getStudentById(loggedInUser.getId());
                if (self != null) {
                    selectionComboBox.getItems().add(self);
                    selectionComboBox.setValue(self);
                }
            } else {
                List<Student> students = studentService.getAllStudents();
                for (Student s : students) {
                    selectionComboBox.getItems().add(s);
                }
                if (!students.isEmpty()) {
                    selectionComboBox.setValue(students.get(0));
                }
            }
        } else {
            List<Course> courses = courseService.getAllCourses();
            for (Course c : courses) {
                selectionComboBox.getItems().add(c);
            }
            if (!courses.isEmpty()) {
                selectionComboBox.setValue(courses.get(0));
            }
        }
    }

    @FXML
    private void handleGenerate() {
        String reportType = reportTypeComboBox.getValue();
        Object target = selectionComboBox.getValue();

        if (reportType == null || target == null) {
            showAlert(AlertType.WARNING, "Selection Required", "Please select a Report Type and Target.");
            return;
        }

        if ("Student Report".equalsIgnoreCase(reportType) && target instanceof Student) {
            Student s = (Student) target;
            currentReportData = reportService.generateStudentReport(s.getId());
        } else if ("Course Report".equalsIgnoreCase(reportType) && target instanceof Course) {
            Course c = (Course) target;
            currentReportData = reportService.generateCourseReport(c.getId());
        } else {
            showAlert(AlertType.ERROR, "Mismatch", "Target object type does not match report type.");
            return;
        }

        renderTable();
    }

    private void renderTable() {
        reportTable.getColumns().clear();
        reportTable.getItems().clear();

        if (currentReportData == null || currentReportData.isEmpty()) {
            return;
        }

        String[] headers = currentReportData.get(0);
        for (int i = 0; i < headers.length; i++) {
            final int colIndex = i;
            TableColumn<String[], String> col = new TableColumn<String[], String>(headers[i]);
            col.setPrefWidth(180.0);
            col.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<String[], String>, ObservableValue<String>>() {
                @Override
                public ObservableValue<String> call(TableColumn.CellDataFeatures<String[], String> param) {
                    if (param.getValue() != null && colIndex < param.getValue().length) {
                        return new SimpleStringProperty(param.getValue()[colIndex]);
                    }
                    return new SimpleStringProperty("");
                }
            });
            reportTable.getColumns().add(col);
        }

        ObservableList<String[]> dataRows = FXCollections.observableArrayList();
        for (int i = 1; i < currentReportData.size(); i++) {
            dataRows.add(currentReportData.get(i));
        }

        reportTable.setItems(dataRows);
    }

    @FXML
    private void handleExportCsv() {
        if (currentReportData == null || currentReportData.size() <= 1) {
            showAlert(AlertType.WARNING, "No Data", "Please generate a report first before exporting.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Report CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
        fileChooser.setInitialFileName("performance_report.csv");

        File file = fileChooser.showSaveDialog(SceneNavigator.getStage());
        if (file != null) {
            try {
                CsvExporter.exportToCsv(currentReportData, file.getAbsolutePath());
                showAlert(AlertType.INFORMATION, "Export Succeeded", "Report successfully exported to:\n" + file.getAbsolutePath());
            } catch (IOException e) {
                showAlert(AlertType.ERROR, "Export Failed", "Error saving CSV file: " + e.getMessage());
            }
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
