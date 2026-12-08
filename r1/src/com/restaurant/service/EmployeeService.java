package com.restaurant.service;

import com.restaurant.dao.UserDao;
import com.restaurant.exception.DatabaseException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.User;

import java.util.List;

public class EmployeeService {
    private final UserDao userDao = new UserDao();

    public List<User> getAll() throws DatabaseException { return userDao.findAll(); }

    public void add(User u) throws ValidationException, DatabaseException {
        u.validate();
        if (userDao.usernameExists(u.getUsername(), 0))
            throw new ValidationException("اسم المستخدم '" + u.getUsername() + "' مستخدم مسبقاً.");
        userDao.insert(u);
    }

    public void update(User u) throws ValidationException, DatabaseException {
        u.validate();
        if (userDao.usernameExists(u.getUsername(), u.getId()))
            throw new ValidationException("اسم المستخدم '" + u.getUsername() + "' مستخدم مسبقاً.");
        userDao.update(u);
    }

    public void remove(User target, User current) throws ValidationException, DatabaseException {
        if (target.getId() == current.getId())
            throw new ValidationException("لا يمكنك حذف حسابك الشخصي.");
        userDao.delete(target.getId());
    }
}
