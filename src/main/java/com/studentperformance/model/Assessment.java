package com.studentperformance.model;

/**
 * Class representing an assessment in a course (Quiz, Midterm, etc.).
 * Layer: Model / OOP: Part of Composition with Course
 */
public class Assessment {

    private int id;
    private int courseId;
    private String title;
    private String type;
    private double totalMarks;
    private double weightPercent;

    public Assessment() {
    }

    public Assessment(int id, int courseId, String title, String type, double totalMarks, double weightPercent) {
        this.id = id;
        this.courseId = courseId;
        this.title = title;
        this.type = type;
        this.totalMarks = totalMarks;
        this.weightPercent = weightPercent;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(double totalMarks) {
        this.totalMarks = totalMarks;
    }

    public double getWeightPercent() {
        return weightPercent;
    }

    public void setWeightPercent(double weightPercent) {
        this.weightPercent = weightPercent;
    }

    @Override
    public String toString() {
        return title + " (" + type + ", Total: " + totalMarks + ")";
    }
}
