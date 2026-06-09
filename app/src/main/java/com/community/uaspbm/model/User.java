package com.community.uaspbm.model;

public class User {
    private final int id;
    private final String name;
    private final String email;
    private final String employeeNumber;
    private final String role;

    public User(int id, String name, String email, String employeeNumber, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.employeeNumber = employeeNumber;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public String getRole() {
        return role;
    }
}
