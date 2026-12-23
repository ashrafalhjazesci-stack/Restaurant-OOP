package com.restaurant.gui;

import com.restaurant.model.User;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import java.awt.*;

/** نافذة مشتركة للمستخدم بعد الدخول: شريط علوي فيه اسم المستخدم وزر الخروج. */
public abstract class BaseFrame extends JFrame {
    private final User currentUser;

    protected BaseFrame(String title, User currentUser) {
        super(title);
        this.currentUser = currentUser;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        UIUtils.applyRTL(getContentPane());
    }

    public User getCurrentUser() { return currentUser; }

    /** كل نافذة تبني محتواها الخاص. */
    protected abstract JComponent buildContent();

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIUtils.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel name = new JLabel("نظام إدارة المطعم  |  مرحبا : " + currentUser.getDescription());
        name.setForeground(Color.WHITE);
        name.setFont(UIUtils.NORMAL.deriveFont(Font.BOLD, 15f));
        JButton logout = new JButton("تسجيل الخروج");
        logout.setFocusPainted(false);
        logout.addActionListener(e -> {
            if (UIUtils.confirm(this, "هل تريد تسجيل الخروج؟")) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        header.add(name, BorderLayout.LINE_START);
        header.add(logout, BorderLayout.LINE_END);
        return header;
    }
}
