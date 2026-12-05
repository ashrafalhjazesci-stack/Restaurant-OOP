package com.restaurant.model;

public class Admin extends User {

    public Admin(int id, String fullName, String phone,
              String username, String password, boolean active) {
        super(id, fullName, phone, username, password, active);
    }

    @Override
    public Role getRole() { return Role.ADMIN; }

    @Override
    public boolean hasAdminPrivileges() { return true; }

    @Override
    public String getDescription() {
        return "المدير: " + getFullName();
    }
}
