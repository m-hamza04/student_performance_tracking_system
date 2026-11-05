package com.studentperformance.model;

/**
 * Concrete class representing an Administrator user.
 * Layer: Model / OOP: Inheritance (derived from User)
 */
public class Admin extends User {

    public Admin() {
        super();
        setRole("ADMIN");
    }

    public Admin(int id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash, "ADMIN");
    }
}
