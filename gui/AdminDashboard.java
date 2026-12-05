package com.restaurant.gui;

import com.restaurant.model.User;
import com.restaurant.util.UIUtils;

import javax.swing.*;

/** لوحة تحكم المدير. */
public class AdminDashboard extends BaseFrame {

    public AdminDashboard(User admin) {
        super("نظام إدارة المطعم - لوحة المدير", admin);
    }

    @Override
    protected JComponent buildContent() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UIUtils.NORMAL);
        tabs.addTab("إدارة قائمة الطعام", new MenuPanel());
        tabs.addTab("إدارة الموظفين", new EmployeePanel(getCurrentUser()));
        tabs.addTab("التقارير", new ReportPanel());
        return tabs;
    }
}
