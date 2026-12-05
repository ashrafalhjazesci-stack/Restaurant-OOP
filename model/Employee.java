package com.restaurant.model;

public class Employee extends User {

    public Employee(int id, String fullName, String phone,
              String username, String password, boolean active) {
        super(id, fullName, phone, username, password, active);
    }

    @Override
    public Role getRole() { return Role.EMPLOYEE; }

    @Override
    public boolean hasAdminPrivileges() { return false; }

    @Override
    public String getDescription() {
        return "الموظف: " + getFullName();
    }
}
