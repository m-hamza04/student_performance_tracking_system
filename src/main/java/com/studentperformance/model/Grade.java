package com.studentperformance.model;

/**
 * Class representing a grade obtained in an assessment.
 * Layer: Model
 */
public class Grade {

    private int id;
    private int enrollmentId;
    private int assessmentId;
    private double obtainedMarks;

    public Grade() {
    }

    public Grade(int id, int enrollmentId, int assessmentId, double obtainedMarks) {
        this.id = id;
        this.enrollmentId = enrollmentId;
        this.assessmentId = assessmentId;
        this.obtainedMarks = obtainedMarks;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(int enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public int getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(int assessmentId) {
        this.assessmentId = assessmentId;
    }

    public double getObtainedMarks() {
        return obtainedMarks;
    }

    public void setObtainedMarks(double obtainedMarks) {
        this.obtainedMarks = obtainedMarks;
    }
}
