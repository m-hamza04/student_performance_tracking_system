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
import java.util.ArrayList;
import java.util.List;

/**
 * Strategy implementation to check performance decline across recent assessments.
 * Layer: Strategy / Pattern: Strategy
 */
public class MarksDeclineWarningStrategy implements WarningStrategy {

    public static final int REQUIRED_ASSESSMENT_COUNT = 3;

    private final EnrollmentDAO enrollmentDAO;
    private final GradeDAO gradeDAO;
    private final AssessmentDAO assessmentDAO;

    public MarksDeclineWarningStrategy() {
        this.enrollmentDAO = new EnrollmentDAO();
        this.gradeDAO = new GradeDAO();
        this.assessmentDAO = new AssessmentDAO();
    }

    public MarksDeclineWarningStrategy(EnrollmentDAO enrollmentDAO, GradeDAO gradeDAO, AssessmentDAO assessmentDAO) {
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
        if (grades == null || grades.size() < REQUIRED_ASSESSMENT_COUNT) {
            return null;
        }

        List<Double> percentages = new ArrayList<Double>();
        for (Grade grade : grades) {
            Assessment assessment = assessmentDAO.findById(grade.getAssessmentId());
            if (assessment != null && assessment.getTotalMarks() > 0) {
                double pct = (grade.getObtainedMarks() / assessment.getTotalMarks()) * 100.0;
                percentages.add(pct);
            }
        }

        if (percentages.size() < REQUIRED_ASSESSMENT_COUNT) {
            return null;
        }

        int totalCount = percentages.size();
        double p1 = percentages.get(totalCount - 3);
        double p2 = percentages.get(totalCount - 2);
        double p3 = percentages.get(totalCount - 1);

        // Check if strictly decreasing
        if (p1 > p2 && p2 > p3) {
            String formattedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            String message = String.format("Performance decline in %s: Last 3 scores consistently dropped (%.1f%% -> %.1f%% -> %.1f%%)",
                    course.getCode(), p1, p2, p3);
            return new Alert(0, student.getId(), course.getId(), "ALERT", message, formattedDate, false);
        }

        return null;
    }
}
