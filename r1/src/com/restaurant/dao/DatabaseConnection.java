package com.restaurant.dao;

import com.restaurant.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton مسؤول عن الاتصال بقاعدة بيانات SQLite3.
 * يُنشأ الملف "restaurant.db" تلقائياً مع الجداول والبيانات الأولية.
 */
public final class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:restaurant.db";

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() { }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }

    public Connection getConnection() throws DatabaseException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(URL);
                try (Statement st = connection.createStatement()) {
                    st.execute("PRAGMA foreign_keys = ON");
                }
                createSchema();
            }
            return connection;
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("لم يتم العثور على مشغّل SQLite. أضف ملف sqlite-jdbc.jar إلى المشروع.", e);
        } catch (SQLException e) {
            throw new DatabaseException("تعذّر الاتصال بقاعدة البيانات: " + e.getMessage(), e);
        }
    }

    /** ينشئ الجداول والبيانات الأولية إذا لم تكن موجودة. */
    private void createSchema() throws SQLException {
        String[] sql = {
            "CREATE TABLE IF NOT EXISTS users ("
          + " user_id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL, phone TEXT,"
          + " username TEXT NOT NULL UNIQUE, password TEXT NOT NULL,"
          + " role TEXT NOT NULL CHECK (role IN ('ADMIN','EMPLOYEE')),"
          + " active INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0,1)),"
          + " created_at TEXT DEFAULT (datetime('now','localtime')))",

            "CREATE TABLE IF NOT EXISTS menu_items ("
          + " item_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL,"
          + " category TEXT NOT NULL CHECK (category IN ('MEAL','DRINK')),"
          + " price REAL NOT NULL CHECK (price > 0),"
          + " portion TEXT CHECK (portion IN ('SMALL','MEDIUM','LARGE')),"
          + " available INTEGER NOT NULL DEFAULT 1 CHECK (available IN (0,1)))",

            "CREATE TABLE IF NOT EXISTS orders ("
          + " order_id INTEGER PRIMARY KEY AUTOINCREMENT, employee_id INTEGER NOT NULL,"
          + " order_date TEXT NOT NULL, total REAL NOT NULL,"
          + " status TEXT NOT NULL DEFAULT 'PAID' CHECK (status IN ('PAID','CANCELLED')),"
          + " FOREIGN KEY (employee_id) REFERENCES users(user_id))",

            "CREATE TABLE IF NOT EXISTS order_items ("
          + " order_item_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL,"
          + " item_id INTEGER NOT NULL, quantity INTEGER NOT NULL CHECK (quantity > 0),"
          + " unit_price REAL NOT NULL,"
          + " FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,"
          + " FOREIGN KEY (item_id) REFERENCES menu_items(item_id))",

            "CREATE TABLE IF NOT EXISTS payments ("
          + " payment_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL UNIQUE,"
          + " method TEXT NOT NULL CHECK (method IN ('CASH','CARD')),"
          + " amount_paid REAL NOT NULL, change_amount REAL NOT NULL DEFAULT 0,"
          + " payment_date TEXT NOT NULL,"
          + " FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE)",
          
       // جدول الرسائل
          "CREATE TABLE IF NOT EXISTS messages ("
          + " message_id INTEGER PRIMARY KEY AUTOINCREMENT,"
          + " sender_id INTEGER NOT NULL,"
          + " recipient_id INTEGER,"
          + " message_text TEXT NOT NULL,"
          + " sent_at TEXT NOT NULL DEFAULT (datetime('now','localtime')),"
          + " FOREIGN KEY (sender_id) REFERENCES users(user_id),"
          + " FOREIGN KEY (recipient_id) REFERENCES users(user_id))",

          // فهرس لتسريع الوصول إلى الرسائل
          "CREATE INDEX IF NOT EXISTS idx_messages_sender "
          + "ON messages(sender_id)",

          "CREATE INDEX IF NOT EXISTS idx_messages_recipient "
          + "ON messages(recipient_id)",
          
          
       // جدول تتبع الرسائل المقروءة
          "CREATE TABLE IF NOT EXISTS message_reads ("
          + " message_id INTEGER NOT NULL,"
          + " user_id INTEGER NOT NULL,"
          + " read_at TEXT NOT NULL DEFAULT (datetime('now','localtime')),"
          + " PRIMARY KEY (message_id, user_id),"
          + " FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE,"
          + " FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE)",

          // فهرس لتسريع البحث عن الرسائل غير المقروءة
          "CREATE INDEX IF NOT EXISTS idx_message_reads_user "
          + "ON message_reads(user_id, message_id)",
          
          
          
            "INSERT OR IGNORE INTO users (user_id, full_name, phone, username, password, role) VALUES"
          + " (1,'مدير النظام','0910000000','admin','admin123','ADMIN'),"
          + " (2,'أحمد علي','0920000000','ahmed','1234','EMPLOYEE')",

            "INSERT OR IGNORE INTO menu_items (item_id, name, category, price, portion) VALUES"
          + " (1,'كبسة لحم','MEAL',35.00,'LARGE'), (2,'شاورما دجاج','MEAL',12.00,'MEDIUM'),"
          + " (3,'برجر لحم','MEAL',18.00,'MEDIUM'), (4,'بيتزا مارجريتا','MEAL',25.00,'LARGE'),"
          + " (5,'سلطة خضراء','MEAL',8.00,'SMALL'),"
          + " (6,'عصير برتقال','DRINK',6.00,NULL), (7,'مياه معدنية','DRINK',2.00,NULL),"
          + " (8,'مشروب غازي','DRINK',3.00,NULL), (9,'شاي','DRINK',3.00,NULL)"
        };
        try (Statement st = connection.createStatement()) {
            for (String s : sql) st.executeUpdate(s);
        }
    }

    /** يرجع رقم آخر سجل تمت إضافته. */
    public static int lastInsertId(Connection c) throws SQLException {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException ignored) {
            // إغلاق عند الخروج
        }
    }
}
