package com.studentperformance.model;

/**
 * Class representing an early warning alert generated for a student.
 * Layer: Model
 */
public class Alert {

    private int id;
    private int studentId;
    private int courseId;
    private String level; // "WARNING", "CRITICAL", "AT_RISK", "ALERT"
    private String message;
    private String createdAt;
    private boolean read;

    public Alert() {
    }

    public Alert(int id, int studentId, int courseId, String level, String message, String createdAt, boolean read) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.level = level;
        this.message = message;
        this.createdAt = createdAt;
        this.read = read;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }
}
