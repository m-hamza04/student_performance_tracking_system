package com.studentperformance.model;

/**
 * Concrete class representing a Student user.
 * Layer: Model / OOP: Inheritance (derived from User)
 */
public class Student extends User {

    private String rollNumber;
    private String department;
    private int semester;

    public Student() {
        super();
        setRole("STUDENT");
    }

    public Student(int id, String name, String email, String passwordHash,
                   String rollNumber, String department, int semester) {
        super(id, name, email, passwordHash, "STUDENT");
        this.rollNumber = rollNumber;
        this.department = department;
        this.semester = semester;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    @Override
    public String toString() {
        return getName() + " (" + rollNumber + ")";
    }
}
