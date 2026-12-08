package com.restaurant.model;

/** الصنف الأساسي المجرد لأي شخص في النظام. */
public abstract class Person {
    private int id;
    private String fullName;
    private String phone;

    protected Person(int id, String fullName, String phone) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    /** كل صنف فرعي يصف نفسه بطريقة مختلفة. */
    public abstract String getDescription();

    @Override
    public String toString() { return fullName; }
}
