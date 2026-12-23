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
        setUndecorated(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 380);
        setResizable(true);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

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
     // إنشاء الحاوية الرئيسية
        JPanel mainPanel = new JPanel(new BorderLayout());

        // إضافة شريط العنوان
        mainPanel.add(buildTitleBar(), BorderLayout.NORTH);

        // إضافة محتوى تسجيل الدخول
        mainPanel.add(panel, BorderLayout.CENTER);

        add(mainPanel);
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
    
    
    private JPanel buildTitleBar() {

        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(new Color(120, 20, 20));
        titleBar.setPreferredSize(new Dimension(0, 38));

        JLabel titleLabel = new JLabel("  نظام إدارة المطعم");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        // أزرار التحكم
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonsPanel.setOpaque(false);

        JButton closeButton = new JButton("×");
        JButton maximizeButton = new JButton();
        JButton minimizeButton = new JButton("−");

        // رسم مربع التكبير
        maximizeButton.setIcon(new javax.swing.Icon() {

            @Override
            public int getIconWidth() {
                return 12;
            }

            @Override
            public int getIconHeight() {
                return 12;
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(Color.WHITE);
                g.drawRect(x + 1, y + 1, 10, 10);
            }
        });

        styleWindowButton(closeButton, new Color(190, 45, 45));
        styleWindowButton(maximizeButton, new Color(120, 20, 20));
        styleWindowButton(minimizeButton, new Color(120, 20, 20));

        closeButton.addActionListener(e -> dispose());

        minimizeButton.addActionListener(e ->
                setState(JFrame.ICONIFIED)
        );

        maximizeButton.addActionListener(e -> {

            if ((getExtendedState() & JFrame.MAXIMIZED_BOTH)
                    == JFrame.MAXIMIZED_BOTH) {

                setExtendedState(JFrame.NORMAL);

            } else {

                setExtendedState(JFrame.MAXIMIZED_BOTH);
            }
        });

        // ترتيب الأزرار من اليسار إلى اليمين
        buttonsPanel.add(minimizeButton);
        buttonsPanel.add(maximizeButton);
        buttonsPanel.add(closeButton);

        titleBar.add(buttonsPanel, BorderLayout.WEST);
        titleBar.add(titleLabel, BorderLayout.EAST);

        // تحريك النافذة بالماوس
        final Point[] mouseDown = new Point[1];

        titleBar.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                mouseDown[0] = e.getPoint();
            }
        });

        titleBar.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (mouseDown[0] != null) {
                    Point location = getLocation();

                    setLocation(
                            location.x + e.getX() - mouseDown[0].x,
                            location.y + e.getY() - mouseDown[0].y
                    );
                }
            }
        });

        return titleBar;
    }
    
    private void styleWindowButton(JButton button, Color background) {

        button.setPreferredSize(new Dimension(42, 38));
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
