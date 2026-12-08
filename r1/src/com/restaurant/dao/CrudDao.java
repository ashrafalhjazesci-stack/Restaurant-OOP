package com.restaurant.dao;

import com.restaurant.exception.DatabaseException;

import java.util.List;

/** عقد عام لعمليات قاعدة البيانات الأساسية. */
public interface CrudDao<T> {
    void insert(T entity) throws DatabaseException;
    void update(T entity) throws DatabaseException;
    void delete(int id) throws DatabaseException;
    T findById(int id) throws DatabaseException;
    List<T> findAll() throws DatabaseException;
}
