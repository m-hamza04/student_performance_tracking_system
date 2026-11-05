package com.studentperformance.strategy;

import com.studentperformance.dao.AttendanceDAO;
import com.studentperformance.dao.EnrollmentDAO;
import com.studentperformance.model.Alert;
import com.studentperformance.model.Course;
import com.studentperformance.model.Enrollment;
import com.studentperformance.model.Student;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Strategy implementation to check attendance-based early warnings.
 * Layer: Strategy / Pattern: Strategy
 */
public class AttendanceWarningStrategy implements WarningStrategy {

    public static final double MINIMUM_ATTENDANCE_PERCENT = 75.0;
    public static final double CRITICAL_ATTENDANCE_PERCENT = 60.0;

    private final EnrollmentDAO enrollmentDAO;
    private final AttendanceDAO attendanceDAO;

    public AttendanceWarningStrategy() {
        this.enrollmentDAO = new EnrollmentDAO();
        this.attendanceDAO = new AttendanceDAO();
    }

    public AttendanceWarningStrategy(EnrollmentDAO enrollmentDAO, AttendanceDAO attendanceDAO) {
        this.enrollmentDAO = enrollmentDAO;
        this.attendanceDAO = attendanceDAO;
    }

    @Override
    public Alert check(Student student, Course course) {
        if (student == null || course == null) {
            return null;
        }

        Enrollment enrollment = enrollmentDAO.findByStudentAndCourse(student.getId(), course.getId());
        if (enrollment == null) {
            return null;
        }

        int totalClasses = attendanceDAO.countByEnrollmentId(enrollment.getId());
        if (totalClasses == 0) {
            return null;
        }

        int presentCount = attendanceDAO.countByEnrollmentIdAndStatus(enrollment.getId(), "PRESENT");
        double percentage = (presentCount * 100.0) / totalClasses;

        String formattedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        if (percentage < CRITICAL_ATTENDANCE_PERCENT) {
            String message = String.format("Critical attendance: %.1f%% in %s (below %.0f%% critical threshold)",
                    percentage, course.getCode(), CRITICAL_ATTENDANCE_PERCENT);
            return new Alert(0, student.getId(), course.getId(), "CRITICAL", message, formattedDate, false);
        } else if (percentage < MINIMUM_ATTENDANCE_PERCENT) {
            String message = String.format("Low attendance: %.1f%% in %s (below %.0f%% minimum requirement)",
                    percentage, course.getCode(), MINIMUM_ATTENDANCE_PERCENT);
            return new Alert(0, student.getId(), course.getId(), "WARNING", message, formattedDate, false);
        }

        return null;
    }
}
