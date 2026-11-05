package com.studentperformance.controller;

import com.studentperformance.model.Course;
import com.studentperformance.model.Enrollment;
import com.studentperformance.model.Student;
import com.studentperformance.model.Teacher;
import com.studentperformance.model.User;
import com.studentperformance.service.CourseService;
import com.studentperformance.service.StudentService;
import com.studentperformance.service.TeacherService;
import com.studentperformance.util.SceneNavigator;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Optional;

/**
 * Controller for managing courses and student course enrollments.
 * Layer: Controller
 */
public class CourseController {

    @FXML
    private TableView<Course> courseTable;

    @FXML
    private TableColumn<Course, Integer> idColumn;

    @FXML
    private TableColumn<Course, String> codeColumn;

    @FXML
    private TableColumn<Course, String> nameColumn;

    @FXML
    private TableColumn<Course, Integer> creditHoursColumn;

    @FXML
    private TableColumn<Course, String> teacherColumn;

    @FXML
    private TextField codeField;

    @FXML
    private TextField courseNameField;

    @FXML
    private TextField creditHoursField;

    @FXML
    private ComboBox<Teacher> teacherComboBox;

    @FXML
    private ComboBox<Student> studentComboBox;

    @FXML
    private TableView<Student> enrollmentTable;

    @FXML
    private TableColumn<Student, String> rollNumberColumn;

    @FXML
    private TableColumn<Student, String> studentNameColumn;

    private final CourseService courseService;
    private final TeacherService teacherService;
    private final StudentService studentService;

    private final ObservableList<Course> courseList;
    private final ObservableList<Student> enrolledList;

    public CourseController() {
        this.courseService = new CourseService();
        this.teacherService = new TeacherService();
        this.studentService = new StudentService();
        this.courseList = FXCollections.observableArrayList();
        this.enrolledList = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<Course, Integer>("id"));
        codeColumn.setCellValueFactory(new PropertyValueFactory<Course, String>("code"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<Course, String>("name"));
        creditHoursColumn.setCellValueFactory(new PropertyValueFactory<Course, Integer>("creditHours"));

        teacherColumn.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Course, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Course, String> param) {
                if (param.getValue() != null) {
                    int teacherId = param.getValue().getTeacherId();
                    Teacher teacher = teacherService.getTeacherById(teacherId);
                    if (teacher != null) {
                        return new SimpleStringProperty(teacher.getName());
                    }
                }
                return new SimpleStringProperty("Unassigned");
            }
        });

        rollNumberColumn.setCellValueFactory(new PropertyValueFactory<Student, String>("rollNumber"));
        studentNameColumn.setCellValueFactory(new PropertyValueFactory<Student, String>("name"));

        setupComboBoxes();
        loadCourses();

        courseTable.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Course>() {
            @Override
            public void changed(ObservableValue<? extends Course> observable, Course oldValue, Course newValue) {
                if (newValue != null) {
                    codeField.setText(newValue.getCode());
                    courseNameField.setText(newValue.getName());
                    creditHoursField.setText(String.valueOf(newValue.getCreditHours()));

                    // Match teacher
                    for (Teacher t : teacherComboBox.getItems()) {
                        if (t.getId() == newValue.getTeacherId()) {
                            teacherComboBox.setValue(t);
                            break;
                        }
                    }

                    loadEnrolledStudents(newValue.getId());
                } else {
                    enrolledList.clear();
                }
            }
        });
    }

    private void setupComboBoxes() {
        List<Teacher> teachers = teacherService.getAllTeachers();
        teacherComboBox.setItems(FXCollections.observableArrayList(teachers));
        teacherComboBox.setConverter(new StringConverter<Teacher>() {
            @Override
            public String toString(Teacher object) {
                return (object != null) ? object.getName() + " (" + object.getDepartment() + ")" : "";
            }

            @Override
            public Teacher fromString(String string) {
                return null;
            }
        });

        List<Student> students = studentService.getAllStudents();
        studentComboBox.setItems(FXCollections.observableArrayList(students));
        studentComboBox.setConverter(new StringConverter<Student>() {
            @Override
            public String toString(Student object) {
                return (object != null) ? object.getRollNumber() + " - " + object.getName() : "";
            }

            @Override
            public Student fromString(String string) {
                return null;
            }
        });
    }

    private void loadCourses() {
        courseList.clear();
        List<Course> all = courseService.getAllCourses();
        for (Course c : all) {
            courseList.add(c);
        }
        courseTable.setItems(courseList);
    }

    private void loadEnrolledStudents(int courseId) {
        enrolledList.clear();
        List<Student> students = studentService.getStudentsByCourseId(courseId);
        for (Student s : students) {
            enrolledList.add(s);
        }
        enrollmentTable.setItems(enrolledList);
    }

    @FXML
    private void handleAdd() {
        String code = codeField.getText() != null ? codeField.getText().trim() : "";
        String name = courseNameField.getText() != null ? courseNameField.getText().trim() : "";
        String creditsStr = creditHoursField.getText() != null ? creditHoursField.getText().trim() : "";
        Teacher teacher = teacherComboBox.getValue();

        if (code.isEmpty() || name.isEmpty() || creditsStr.isEmpty() || teacher == null) {
            showAlert(AlertType.ERROR, "Validation Error", "Please provide Code, Name, Credit Hours, and Teacher.");
            return;
        }

        int credits;
        try {
            credits = Integer.parseInt(creditsStr);
        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Validation Error", "Credit hours must be a number.");
            return;
        }

        Course course = new Course(0, code, name, credits, teacher.getId());
        courseService.addCourse(course);
        loadCourses();
        handleClear();
        showAlert(AlertType.INFORMATION, "Success", "Course created successfully.");
    }

    @FXML
    private void handleUpdate() {
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a course to update.");
            return;
        }

        String code = codeField.getText() != null ? codeField.getText().trim() : "";
        String name = courseNameField.getText() != null ? courseNameField.getText().trim() : "";
        String creditsStr = creditHoursField.getText() != null ? creditHoursField.getText().trim() : "";
        Teacher teacher = teacherComboBox.getValue();

        if (code.isEmpty() || name.isEmpty() || creditsStr.isEmpty() || teacher == null) {
            showAlert(AlertType.ERROR, "Validation Error", "Please fill in all course fields.");
            return;
        }

        int credits;
        try {
            credits = Integer.parseInt(creditsStr);
        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Validation Error", "Credit hours must be an integer.");
            return;
        }

        selected.setCode(code);
        selected.setName(name);
        selected.setCreditHours(credits);
        selected.setTeacherId(teacher.getId());

        courseService.updateCourse(selected);
        loadCourses();
        showAlert(AlertType.INFORMATION, "Success", "Course updated successfully.");
    }

    @FXML
    private void handleDelete() {
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a course to delete.");
            return;
        }

        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Course");
        confirm.setContentText("Are you sure you want to delete course " + selected.getCode() + "?");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            courseService.deleteCourse(selected.getId());
            loadCourses();
            handleClear();
            showAlert(AlertType.INFORMATION, "Success", "Course removed.");
        }
    }

    @FXML
    private void handleClear() {
        codeField.setText("");
        courseNameField.setText("");
        creditHoursField.setText("");
        teacherComboBox.setValue(null);
        courseTable.getSelectionModel().clearSelection();
        enrolledList.clear();
    }

    @FXML
    private void handleEnroll() {
        Course selectedCourse = courseTable.getSelectionModel().getSelectedItem();
        Student selectedStudent = studentComboBox.getValue();

        if (selectedCourse == null) {
            showAlert(AlertType.WARNING, "Course Missing", "Please select a course from the table first.");
            return;
        }
        if (selectedStudent == null) {
            showAlert(AlertType.WARNING, "Student Missing", "Please select a student from the dropdown to enroll.");
            return;
        }

        studentService.enrollStudent(selectedStudent.getId(), selectedCourse.getId());
        loadEnrolledStudents(selectedCourse.getId());
        studentComboBox.setValue(null);
        showAlert(AlertType.INFORMATION, "Success", selectedStudent.getName() + " enrolled into " + selectedCourse.getCode());
    }

    @FXML
    private void handleRemoveEnrollment() {
        Course selectedCourse = courseTable.getSelectionModel().getSelectedItem();
        Student selectedStudent = enrollmentTable.getSelectionModel().getSelectedItem();

        if (selectedCourse == null || selectedStudent == null) {
            showAlert(AlertType.WARNING, "No Selection", "Select an enrolled student to remove.");
            return;
        }

        Enrollment enrollment = studentService.getEnrollment(selectedStudent.getId(), selectedCourse.getId());
        if (enrollment != null) {
            studentService.unenrollStudent(enrollment.getId());
            loadEnrolledStudents(selectedCourse.getId());
            showAlert(AlertType.INFORMATION, "Success", "Enrollment removed.");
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
    private void handleCourses() { SceneNavigator.switchTo("fxml/courses.fxml"); }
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
