package com.studentperformance.service;

import com.studentperformance.dao.AlertDAO;
import com.studentperformance.dao.CourseDAO;
import com.studentperformance.dao.EnrollmentDAO;
import com.studentperformance.dao.StudentDAO;
import com.studentperformance.model.Alert;
import com.studentperformance.model.Course;
import com.studentperformance.model.Enrollment;
import com.studentperformance.model.Student;

import java.util.ArrayList;
import java.util.List;

/**
 * Service generating tabular reports for students and courses.
 * Layer: Service
 */
public class ReportService {

    private final StudentDAO studentDAO;
    private final CourseDAO courseDAO;
    private final EnrollmentDAO enrollmentDAO;
    private final AttendanceService attendanceService;
    private final PerformanceService performanceService;
    private final AlertDAO alertDAO;

    public ReportService() {
        this.studentDAO = new StudentDAO();
        this.courseDAO = new CourseDAO();
        this.enrollmentDAO = new EnrollmentDAO();
        this.attendanceService = new AttendanceService();
        this.performanceService = new PerformanceService();
        this.alertDAO = new AlertDAO();
    }

    public List<String[]> generateStudentReport(int studentId) {
        List<String[]> report = new ArrayList<String[]>();
        report.add(new String[]{"Course Code", "Course Name", "Attendance %", "Average Marks %", "Alerts"});

        List<Enrollment> enrollments = enrollmentDAO.findByStudentId(studentId);
        List<Alert> allStudentAlerts = alertDAO.findByStudentId(studentId);

        for (Enrollment enrollment : enrollments) {
            Course course = courseDAO.findById(enrollment.getCourseId());
            if (course != null) {
                double attendancePct = attendanceService.calculateAttendancePercentage(enrollment.getId());
                double marksPct = performanceService.calculateAverageMarks(enrollment.getId(), course.getId());

                int alertCount = 0;
                for (Alert alert : allStudentAlerts) {
                    if (alert.getCourseId() == course.getId()) {
                        alertCount++;
                    }
                }

                report.add(new String[]{
                        course.getCode(),
                        course.getName(),
                        String.format("%.1f%%", attendancePct),
                        String.format("%.1f%%", marksPct),
                        String.valueOf(alertCount)
                });
            }
        }

        return report;
    }

    public List<String[]> generateCourseReport(int courseId) {
        List<String[]> report = new ArrayList<String[]>();
        report.add(new String[]{"Roll Number", "Student Name", "Attendance %", "Average Marks %", "Status"});

        List<Enrollment> enrollments = enrollmentDAO.findByCourseId(courseId);
        for (Enrollment enrollment : enrollments) {
            Student student = studentDAO.findById(enrollment.getStudentId());
            if (student != null) {
                double attendancePct = attendanceService.calculateAttendancePercentage(enrollment.getId());
                double marksPct = performanceService.calculateAverageMarks(enrollment.getId(), courseId);

                String status = "Good";
                if (attendancePct < 75.0 || marksPct < 50.0) {
                    status = "At Risk";
                }

                report.add(new String[]{
                        student.getRollNumber(),
                        student.getName(),
                        String.format("%.1f%%", attendancePct),
                        String.format("%.1f%%", marksPct),
                        status
                });
            }
        }

        return report;
    }
}
