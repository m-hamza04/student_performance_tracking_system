package com.studentperformance.strategy;

import com.studentperformance.dao.AssessmentDAO;
import com.studentperformance.dao.EnrollmentDAO;
import com.studentperformance.dao.GradeDAO;
import com.studentperformance.model.Alert;
import com.studentperformance.model.Assessment;
import com.studentperformance.model.Course;
import com.studentperformance.model.Enrollment;
import com.studentperformance.model.Grade;
import com.studentperformance.model.Student;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Strategy implementation to check low average marks early warnings.
 * Layer: Strategy / Pattern: Strategy
 */
public class LowMarksWarningStrategy implements WarningStrategy {

    public static final double MINIMUM_MARKS_PERCENT = 50.0;

    private final EnrollmentDAO enrollmentDAO;
    private final GradeDAO gradeDAO;
    private final AssessmentDAO assessmentDAO;

    public LowMarksWarningStrategy() {
        this.enrollmentDAO = new EnrollmentDAO();
        this.gradeDAO = new GradeDAO();
        this.assessmentDAO = new AssessmentDAO();
    }

    public LowMarksWarningStrategy(EnrollmentDAO enrollmentDAO, GradeDAO gradeDAO, AssessmentDAO assessmentDAO) {
        this.enrollmentDAO = enrollmentDAO;
        this.gradeDAO = gradeDAO;
        this.assessmentDAO = assessmentDAO;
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

        List<Grade> grades = gradeDAO.findByEnrollmentId(enrollment.getId());
        if (grades == null || grades.isEmpty()) {
            return null;
        }

        double totalPercentages = 0.0;
        int gradedCount = 0;

        for (Grade grade : grades) {
            Assessment assessment = assessmentDAO.findById(grade.getAssessmentId());
            if (assessment != null && assessment.getTotalMarks() > 0) {
                double pct = (grade.getObtainedMarks() / assessment.getTotalMarks()) * 100.0;
                totalPercentages += pct;
                gradedCount++;
            }
        }

        if (gradedCount == 0) {
            return null;
        }

        double averagePercentage = totalPercentages / gradedCount;

        if (averagePercentage < MINIMUM_MARKS_PERCENT) {
            String formattedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            String message = String.format("Low marks: Average score is %.1f%% in %s (threshold: %.0f%%)",
                    averagePercentage, course.getCode(), MINIMUM_MARKS_PERCENT);
            return new Alert(0, student.getId(), course.getId(), "AT_RISK", message, formattedDate, false);
        }

        return null;
    }
}
