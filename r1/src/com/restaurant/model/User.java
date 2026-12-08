package com.restaurant.model;

import com.restaurant.exception.ValidationException;

/** مستخدم يستطيع تسجيل الدخول. صنف مجرد: إما مدير أو موظف. */
public abstract class User extends Person implements Validatable {
    private String username;
    private String password;
    private boolean active;

    protected User(int id, String fullName, String phone,
                   String username, String password, boolean active) {
        super(id, fullName, phone);
        this.username = username;
        this.password = password;
        this.active = active;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public abstract Role getRole();

    public abstract boolean hasAdminPrivileges();

    @Override
    public void validate() throws ValidationException {
        if (getFullName() == null || getFullName().isBlank())
            throw new ValidationException("الاسم الكامل مطلوب.");
        if (username == null || username.trim().length() < 3)
            throw new ValidationException("اسم المستخدم يجب أن يكون 3 أحرف على الأقل.");
        if (password == null || password.length() < 4)
            throw new ValidationException("كلمة المرور يجب أن تكون 4 أحرف على الأقل.");
        if (getPhone() != null && !getPhone().isBlank() && !getPhone().matches("\\d{7,15}"))
            throw new ValidationException("رقم الهاتف يجب أن يحتوي على 7 إلى 15 رقماً فقط.");
    }
}
