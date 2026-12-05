package com.restaurant.exception;

/** يغلّف أخطاء SQL في استثناء خاص بالنظام. */
public class DatabaseException extends Exception {
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
