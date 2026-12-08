package com.restaurant.model;

import com.restaurant.exception.ValidationException;

/** واجهة لأي كائن يستطيع التحقق من صحة بياناته. */
public interface Validatable {
    void validate() throws ValidationException;
}
