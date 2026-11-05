package com.studentperformance.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Class representing an academic course.
 * Layer: Model / OOP: Aggregation (enrolled Students) and Composition (Assessments)
 */
public class Course {

    private int id;
    private String code;
    private String name;
    private int creditHours;
    private int teacherId;
    private List<Assessment> assessments;
    private List<Student> enrolledStudents;

    public Course() {
        this.assessments = new ArrayList<Assessment>();
        this.enrolledStudents = new ArrayList<Student>();
    }

    public Course(int id, String code, String name, int creditHours, int teacherId) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.creditHours = creditHours;
        this.teacherId = teacherId;
        this.assessments = new ArrayList<Assessment>();
        this.enrolledStudents = new ArrayList<Student>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(int creditHours) {
        this.creditHours = creditHours;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    public List<Assessment> getAssessments() {
        return assessments;
    }

    public void setAssessments(List<Assessment> assessments) {
        this.assessments = assessments;
    }

    public void addAssessment(Assessment assessment) {
        if (this.assessments == null) {
            this.assessments = new ArrayList<Assessment>();
        }
        this.assessments.add(assessment);
    }

    public void removeAssessment(Assessment assessment) {
        if (this.assessments != null) {
            this.assessments.remove(assessment);
        }
    }

    public List<Student> getEnrolledStudents() {
        return enrolledStudents;
    }

    public void setEnrolledStudents(List<Student> enrolledStudents) {
        this.enrolledStudents = enrolledStudents;
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
