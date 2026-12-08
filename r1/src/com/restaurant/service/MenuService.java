package com.restaurant.service;

import com.restaurant.dao.MenuItemDao;
import com.restaurant.exception.DatabaseException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.MenuItem;

import java.util.List;

public class MenuService {
    private final MenuItemDao menuItemDao = new MenuItemDao();

    public List<MenuItem> getAll() throws DatabaseException { return menuItemDao.findAll(); }

    public List<MenuItem> getAvailableMenu() throws DatabaseException { return menuItemDao.findAvailable(); }

    public void save(MenuItem item) throws ValidationException, DatabaseException {
        item.validate();   // Polymorphism: الوجبة تتحقق أيضاً من الحجم
        if (item.getId() == 0) menuItemDao.insert(item);
        else menuItemDao.update(item);
    }

    public void remove(int id) throws DatabaseException { menuItemDao.delete(id); }
}
