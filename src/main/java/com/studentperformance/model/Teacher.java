package com.studentperformance.model;

/**
 * Concrete class representing a Teacher user.
 * Layer: Model / OOP: Inheritance (derived from User)
 */
public class Teacher extends User {

    private String department;

    public Teacher() {
        super();
        setRole("TEACHER");
    }

    public Teacher(int id, String name, String email, String passwordHash, String department) {
        super(id, name, email, passwordHash, "TEACHER");
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String toString() {
        return getName() + " (" + department + ")";
    }
}
