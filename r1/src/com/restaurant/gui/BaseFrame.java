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
        setUndecorated(true);

        this.currentUser = currentUser;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // شريط العنوان المخصص
        add(buildTitleBar(), BorderLayout.NORTH);

        // محتوى النافذة
        JPanel contentPanel = new JPanel(new BorderLayout());

        contentPanel.add(buildHeader(), BorderLayout.NORTH);
        contentPanel.add(buildContent(), BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);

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
    
    
    /**
     * إنشاء شريط عنوان مخصص للنافذة.
     */
    private JPanel buildTitleBar() {

        JPanel titleBar = new JPanel(new BorderLayout());
//        titleBar.setBackground(UIUtils.PRIMARY);
        titleBar.setBackground(new Color(120, 20, 20));
        titleBar.setPreferredSize(new Dimension(0, 38));

        JLabel titleLabel = new JLabel("  نظام إدارة المطعم");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(UIUtils.NORMAL.deriveFont(Font.BOLD, 14f));

        // أزرار التحكم بالنافذة
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonsPanel.setOpaque(false);

        JButton minimizeButton = new JButton("−");
        JButton maximizeButton = new JButton();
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
        JButton closeButton = new JButton("×");

        styleWindowButton(closeButton, new Color(190, 45, 45));
//        styleWindowButton(maximizeButton, UIUtils.PRIMARY);
//        styleWindowButton(minimizeButton, UIUtils.PRIMARY);
        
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

        buttonsPanel.add(minimizeButton);
        buttonsPanel.add(maximizeButton);
        buttonsPanel.add(closeButton);

     // أزرار التحكم في الجهة اليسرى
        titleBar.add(buttonsPanel, BorderLayout.WEST);

        // نص النافذة في الجهة اليمنى
        titleLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        titleBar.add(titleLabel, BorderLayout.EAST);

        // السماح بتحريك النافذة بالماوس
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
                if (mouseDown[0] != null
                        && (getExtendedState() & JFrame.MAXIMIZED_BOTH) == 0) {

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

    /**
     * تنسيق أزرار التحكم بالنافذة.
     */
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
