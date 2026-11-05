package com.studentperformance.model;

/**
 * Class representing an attendance entry for a student in a course.
 * Layer: Model
 */
public class Attendance {

    private int id;
    private int enrollmentId;
    private String classDate;
    private String status; // "PRESENT" or "ABSENT"

    public Attendance() {
    }

    public Attendance(int id, int enrollmentId, String classDate, String status) {
        this.id = id;
        this.enrollmentId = enrollmentId;
        this.classDate = classDate;
        this.status = status;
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

    public String getClassDate() {
        return classDate;
    }

    public void setClassDate(String classDate) {
        this.classDate = classDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
