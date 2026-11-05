package com.studentperformance.service;

import com.studentperformance.dao.AssessmentDAO;
import com.studentperformance.dao.GradeDAO;
import com.studentperformance.model.Assessment;
import com.studentperformance.model.Grade;

import java.util.ArrayList;
import java.util.List;

/**
 * Service calculating student academic performance and handling grade submissions.
 * Layer: Service
 */
public class PerformanceService {

    private final GradeDAO gradeDAO;
    private final AssessmentDAO assessmentDAO;

    public PerformanceService() {
        this.gradeDAO = new GradeDAO();
        this.assessmentDAO = new AssessmentDAO();
    }

    public PerformanceService(GradeDAO gradeDAO, AssessmentDAO assessmentDAO) {
        this.gradeDAO = gradeDAO;
        this.assessmentDAO = assessmentDAO;
    }

    public double calculateAverageMarks(int enrollmentId, int courseId) {
        List<Grade> grades = gradeDAO.findByEnrollmentId(enrollmentId);
        if (grades == null || grades.isEmpty()) {
            return 0.0;
        }

        double totalPercent = 0.0;
        int count = 0;

        for (Grade grade : grades) {
            Assessment assessment = assessmentDAO.findById(grade.getAssessmentId());
            if (assessment != null && assessment.getTotalMarks() > 0) {
                double pct = (grade.getObtainedMarks() / assessment.getTotalMarks()) * 100.0;
                totalPercent += pct;
                count++;
            }
        }

        if (count == 0) {
            return 0.0;
        }
        return totalPercent / count;
    }

    public boolean isMarksDecline(int enrollmentId) {
        List<Grade> grades = gradeDAO.findByEnrollmentId(enrollmentId);
        if (grades == null || grades.size() < 3) {
            return false;
        }

        List<Double> percentages = new ArrayList<Double>();
        for (Grade grade : grades) {
            Assessment assessment = assessmentDAO.findById(grade.getAssessmentId());
            if (assessment != null && assessment.getTotalMarks() > 0) {
                double pct = (grade.getObtainedMarks() / assessment.getTotalMarks()) * 100.0;
                percentages.add(pct);
            }
        }

        if (percentages.size() < 3) {
            return false;
        }

        int size = percentages.size();
        double p1 = percentages.get(size - 3);
        double p2 = percentages.get(size - 2);
        double p3 = percentages.get(size - 1);

        return (p1 > p2 && p2 > p3);
    }

    public List<Grade> getGradesByEnrollmentId(int enrollmentId) {
        return gradeDAO.findByEnrollmentId(enrollmentId);
    }

    public void saveGrade(Grade grade) {
        if (grade == null) {
            return;
        }
        Grade existing = gradeDAO.findByEnrollmentIdAndAssessmentId(
                grade.getEnrollmentId(), grade.getAssessmentId());

        if (existing != null) {
            existing.setObtainedMarks(grade.getObtainedMarks());
            gradeDAO.update(existing);
        } else {
            gradeDAO.save(grade);
        }
    }

    public void updateGrade(Grade grade) {
        if (grade != null) {
            gradeDAO.update(grade);
        }
    }

    public Grade getGrade(int enrollmentId, int assessmentId) {
        return gradeDAO.findByEnrollmentIdAndAssessmentId(enrollmentId, assessmentId);
    }
}
