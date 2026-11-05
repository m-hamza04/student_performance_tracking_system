package com.studentperformance.controller;

import com.studentperformance.model.Assessment;
import com.studentperformance.model.Course;
import com.studentperformance.model.Enrollment;
import com.studentperformance.model.Grade;
import com.studentperformance.model.Student;
import com.studentperformance.model.User;
import com.studentperformance.service.CourseService;
import com.studentperformance.service.PerformanceService;
import com.studentperformance.service.StudentService;
import com.studentperformance.service.WarningService;
import com.studentperformance.util.SceneNavigator;
import javafx.beans.property.SimpleDoubleProperty;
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
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.util.List;

/**
 * Controller for managing assessments, marks submission, and grade calculation.
 * Layer: Controller
 */
public class MarksController {

    @FXML
    private ComboBox<Course> courseComboBox;

    @FXML
    private ComboBox<Assessment> assessmentComboBox;

    @FXML
    private TextField assessmentTitleField;

    @FXML
    private ComboBox<String> assessmentTypeComboBox;

    @FXML
    private TextField totalMarksField;

    @FXML
    private TextField weightField;

    @FXML
    private TableView<MarksRow> marksTable;

    @FXML
    private TableColumn<MarksRow, String> rollNumberColumn;

    @FXML
    private TableColumn<MarksRow, String> studentNameColumn;

    @FXML
    private TableColumn<MarksRow, Double> obtainedMarksColumn;

    @FXML
    private TableColumn<MarksRow, Double> totalMarksColumn;

    @FXML
    private TableColumn<MarksRow, String> percentageColumn;

    @FXML
    private TextField obtainedMarksField;

    private final CourseService courseService;
    private final PerformanceService performanceService;
    private final StudentService studentService;
    private final WarningService warningService;

    private final ObservableList<MarksRow> marksRowList;

    public MarksController() {
        this.courseService = new CourseService();
        this.performanceService = new PerformanceService();
        this.studentService = new StudentService();
        this.warningService = new WarningService();
        this.marksRowList = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        rollNumberColumn.setCellValueFactory(new PropertyValueFactory<MarksRow, String>("rollNumber"));
        studentNameColumn.setCellValueFactory(new PropertyValueFactory<MarksRow, String>("studentName"));
        obtainedMarksColumn.setCellValueFactory(new PropertyValueFactory<MarksRow, Double>("obtainedMarks"));
        totalMarksColumn.setCellValueFactory(new PropertyValueFactory<MarksRow, Double>("totalMarks"));
        percentageColumn.setCellValueFactory(new PropertyValueFactory<MarksRow, String>("percentage"));

        assessmentTypeComboBox.setItems(FXCollections.observableArrayList("QUIZ", "MIDTERM", "FINAL", "ASSIGNMENT"));
        assessmentTypeComboBox.setValue("QUIZ");

        setupCourseComboBox();

        courseComboBox.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Course>() {
            @Override
            public void changed(ObservableValue<? extends Course> observable, Course oldValue, Course newValue) {
                if (newValue != null) {
                    loadAssessmentsForCourse(newValue.getId());
                } else {
                    assessmentComboBox.getItems().clear();
                    marksRowList.clear();
                }
            }
        });

        marksTable.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<MarksRow>() {
            @Override
            public void changed(ObservableValue<? extends MarksRow> observable, MarksRow oldValue, MarksRow newValue) {
                if (newValue != null) {
                    obtainedMarksField.setText(String.valueOf(newValue.getObtainedMarks()));
                }
            }
        });
    }

    private void setupCourseComboBox() {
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

        assessmentComboBox.setConverter(new StringConverter<Assessment>() {
            @Override
            public String toString(Assessment object) {
                return (object != null) ? object.getTitle() + " (" + object.getType() + ", " + object.getTotalMarks() + " pts)" : "";
            }

            @Override
            public Assessment fromString(String string) {
                return null;
            }
        });

        if (!courses.isEmpty()) {
            courseComboBox.setValue(courses.get(0));
        }
    }

    private void loadAssessmentsForCourse(int courseId) {
        List<Assessment> assessments = courseService.getAssessmentsByCourseId(courseId);
        assessmentComboBox.setItems(FXCollections.observableArrayList(assessments));
        if (!assessments.isEmpty()) {
            assessmentComboBox.setValue(assessments.get(0));
            handleLoadMarks();
        } else {
            marksRowList.clear();
        }
    }

    @FXML
    private void handleLoadMarks() {
        Course course = courseComboBox.getValue();
        Assessment assessment = assessmentComboBox.getValue();

        if (course == null || assessment == null) {
            showAlert(AlertType.WARNING, "Selection Required", "Please select both a Course and an Assessment.");
            return;
        }

        marksRowList.clear();
        List<Enrollment> enrollments = courseService.getEnrollmentsByCourseId(course.getId());

        for (Enrollment enrollment : enrollments) {
            Student student = studentService.getStudentById(enrollment.getStudentId());
            if (student != null) {
                Grade grade = performanceService.getGrade(enrollment.getId(), assessment.getId());
                double obtained = (grade != null) ? grade.getObtainedMarks() : 0.0;
                double total = assessment.getTotalMarks();
                String pct = String.format("%.1f%%", (total > 0 ? (obtained / total) * 100.0 : 0.0));

                marksRowList.add(new MarksRow(enrollment.getId(), student.getId(), assessment.getId(),
                        student.getRollNumber(), student.getName(), obtained, total, pct));
            }
        }

        marksTable.setItems(marksRowList);
    }

    @FXML
    private void handleAddAssessment() {
        Course course = courseComboBox.getValue();
        if (course == null) {
            showAlert(AlertType.WARNING, "Course Required", "Select a course before adding an assessment.");
            return;
        }

        String title = assessmentTitleField.getText() != null ? assessmentTitleField.getText().trim() : "";
        String type = assessmentTypeComboBox.getValue();
        String totalMarksStr = totalMarksField.getText() != null ? totalMarksField.getText().trim() : "";
        String weightStr = weightField.getText() != null ? weightField.getText().trim() : "";

        if (title.isEmpty() || type == null || totalMarksStr.isEmpty() || weightStr.isEmpty()) {
            showAlert(AlertType.ERROR, "Validation Error", "All assessment fields are required.");
            return;
        }

        double totalMarks;
        double weight;
        try {
            totalMarks = Double.parseDouble(totalMarksStr);
            weight = Double.parseDouble(weightStr);
        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Validation Error", "Total marks and weight must be numerical values.");
            return;
        }

        Assessment assessment = new Assessment(0, course.getId(), title, type, totalMarks, weight);
        courseService.addAssessment(assessment);
        loadAssessmentsForCourse(course.getId());

        assessmentTitleField.setText("");
        totalMarksField.setText("");
        weightField.setText("");
        showAlert(AlertType.INFORMATION, "Success", "Assessment added successfully.");
    }

    @FXML
    private void handleSaveMarks() {
        MarksRow selected = marksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(AlertType.WARNING, "No Row Selected", "Select a student row in the table to submit marks.");
            return;
        }

        String marksStr = obtainedMarksField.getText() != null ? obtainedMarksField.getText().trim() : "";
        if (marksStr.isEmpty()) {
            showAlert(AlertType.ERROR, "Validation Error", "Please enter obtained marks.");
            return;
        }

        double obtained;
        try {
            obtained = Double.parseDouble(marksStr);
        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Validation Error", "Marks must be a valid number.");
            return;
        }

        if (obtained < 0 || obtained > selected.getTotalMarks()) {
            showAlert(AlertType.ERROR, "Range Error", "Marks must be between 0 and " + selected.getTotalMarks());
            return;
        }

        Grade grade = new Grade(0, selected.getEnrollmentId(), selected.getAssessmentId(), obtained);
        performanceService.saveGrade(grade);

        selected.setObtainedMarks(obtained);
        double total = selected.getTotalMarks();
        selected.setPercentage(String.format("%.1f%%", (total > 0 ? (obtained / total) * 100.0 : 0.0)));
        marksTable.refresh();

        showAlert(AlertType.INFORMATION, "Grade Saved", "Marks updated for " + selected.getStudentName());
    }

    @FXML
    private void handleRunWarningCheck() {
        warningService.runAllWarningChecks();
        showAlert(AlertType.INFORMATION, "Scan Complete", "Evaluated academic performance against warning rules. Check the Alerts view for raised alerts.");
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
    private void handleMarks() { SceneNavigator.switchTo("fxml/marks.fxml"); }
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
     * Helper table row model for marks display.
     */
    public static class MarksRow {
        private final int enrollmentId;
        private final int studentId;
        private final int assessmentId;
        private final SimpleStringProperty rollNumber;
        private final SimpleStringProperty studentName;
        private final SimpleDoubleProperty obtainedMarks;
        private final SimpleDoubleProperty totalMarks;
        private final SimpleStringProperty percentage;

        public MarksRow(int enrollmentId, int studentId, int assessmentId, String rollNumber,
                        String studentName, double obtainedMarks, double totalMarks, String percentage) {
            this.enrollmentId = enrollmentId;
            this.studentId = studentId;
            this.assessmentId = assessmentId;
            this.rollNumber = new SimpleStringProperty(rollNumber);
            this.studentName = new SimpleStringProperty(studentName);
            this.obtainedMarks = new SimpleDoubleProperty(obtainedMarks);
            this.totalMarks = new SimpleDoubleProperty(totalMarks);
            this.percentage = new SimpleStringProperty(percentage);
        }

        public int getEnrollmentId() { return enrollmentId; }
        public int getStudentId() { return studentId; }
        public int getAssessmentId() { return assessmentId; }
        public String getRollNumber() { return rollNumber.get(); }
        public String getStudentName() { return studentName.get(); }
        public double getObtainedMarks() { return obtainedMarks.get(); }
        public void setObtainedMarks(double value) { this.obtainedMarks.set(value); }
        public double getTotalMarks() { return totalMarks.get(); }
        public String getPercentage() { return percentage.get(); }
        public void setPercentage(String value) { this.percentage.set(value); }
    }
}
