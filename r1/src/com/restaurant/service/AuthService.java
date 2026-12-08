package com.restaurant.service;

import com.restaurant.dao.UserDao;
import com.restaurant.exception.AuthenticationException;
import com.restaurant.exception.DatabaseException;
import com.restaurant.model.User;

public class AuthService {
    private final UserDao userDao = new UserDao();

    public User login(String username, String password)
            throws AuthenticationException, DatabaseException {
        if (username == null || username.isBlank() || password == null || password.isEmpty())
            throw new AuthenticationException("الرجاء إدخال اسم المستخدم وكلمة المرور.");
        User user = userDao.findByUsername(username.trim());
        if (user == null || !user.getPassword().equals(password))
            throw new AuthenticationException("اسم المستخدم أو كلمة المرور غير صحيحة.");
        if (!user.isActive())
            throw new AuthenticationException("هذا الحساب معطّل.");
        return user;
    }
}
