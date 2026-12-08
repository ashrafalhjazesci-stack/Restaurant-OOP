package com.restaurant.gui;

import com.restaurant.exception.AuthenticationException;
import com.restaurant.exception.DatabaseException;
import com.restaurant.model.User;
import com.restaurant.service.AuthService;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import java.awt.*;

/** حالة الاستخدام 1: تسجيل الدخول. */
public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        super("نظام إدارة المطعم - تسجيل الدخول");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 340);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIUtils.LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 5, 8, 5);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        panel.add(UIUtils.title("نظام إدارة المطعم"), g);
        g.gridwidth = 1; g.gridy = 1;
        panel.add(new JLabel("اسم المستخدم:"), g);
        g.gridx = 1;
        panel.add(txtUsername, g);
        g.gridx = 0; g.gridy = 2;
        panel.add(new JLabel("كلمة المرور:"), g);
        g.gridx = 1;
        panel.add(txtPassword, g);
        JButton btnLogin = UIUtils.button("دخول");
        btnLogin.setBackground(new Color(180, 35, 35));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setOpaque(true);
        btnLogin.setContentAreaFilled(true);
        btnLogin.setBorderPainted(false);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2;
        panel.add(btnLogin, g);

        btnLogin.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(btnLogin);
        add(panel);
        UIUtils.applyRTL(getContentPane());
    }

    private void doLogin() {
        try {
            User user = authService.login(txtUsername.getText(), new String(txtPassword.getPassword()));
            dispose();
            // الصلاحيات حسب الدور
            if (user.hasAdminPrivileges()) new AdminDashboard(user).setVisible(true);
            else new OrderFrame(user).setVisible(true);
        } catch (AuthenticationException ex) {
            UIUtils.error(this, ex.getMessage());
            txtPassword.setText("");
        } catch (DatabaseException ex) {
            UIUtils.error(this, ex.getMessage());
        }
    }
}
