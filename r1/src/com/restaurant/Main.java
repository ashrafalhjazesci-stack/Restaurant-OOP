package com.restaurant;

import com.restaurant.dao.DatabaseConnection;
import com.restaurant.exception.DatabaseException;
import com.restaurant.gui.LoginFrame;
import com.restaurant.util.UIUtils;

import javax.swing.*;

/** نقطة بداية نظام إدارة المطعم. */
public class Main {
    public static void main(String[] args) {
    	
        UIUtils.setupArabicUI();
        
        System.out.print("fffff");
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseConnection.getInstance().getConnection();   // اختبار الاتصال عند البدء
                new LoginFrame().setVisible(true);
            } catch (DatabaseException ex) {
                UIUtils.error(null, ex.getMessage());
                System.exit(1);
            }
        });

        Runtime.getRuntime().addShutdownHook(new Thread(() -> DatabaseConnection.getInstance().close()));
    }
}
