
package com.restaurant.gui;

import com.restaurant.model.User;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * لوحة تحكم المدير.
 */
public class AdminDashboard extends BaseFrame {

    private static final long serialVersionUID = 1L;

    /*
     * ألوان واجهة لوحة المدير.
     */
    private static final Color PRIMARY_RED = new Color(178, 34, 34);
    private static final Color DARK_RED = new Color(145, 25, 25);
    private static final Color BACKGROUND = new Color(245, 247, 250);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color TEXT_COLOR = new Color(35, 40, 50);
    private static final Color MUTED_TEXT = new Color(100, 110, 125);
    private static final Color BORDER_COLOR = new Color(215, 220, 228);

    /*
     * CardLayout للتنقل بين الأقسام.
     */
    private CardLayout cardLayout;
    private JPanel contentPanel;

    /*
     * أزرار القائمة الرئيسية فقط.
     */
    private JButton btnHome;
    private JButton btnMenu;
    private JButton btnEmployees;
    private JButton btnReports;
    private JButton btnChat;

    /*
     * الزر النشط حالياً.
     */
    private JButton activeButton;

    public AdminDashboard(User admin) {
        super("نظام إدارة المطعم - لوحة المدير", admin);
    }

    @Override
    protected JComponent buildContent() {

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JPanel headerPanel = createHeaderPanel();

        /*
         * إنشاء القائمة الجانبية.
         */
        JPanel navigationPanel = createNavigationPanel();

        /*
         * منطقة المحتوى.
         */
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BACKGROUND);

        contentPanel.add(createHomePanel(), "HOME");
        contentPanel.add(new MenuPanel(), "MENU");
        contentPanel.add(new EmployeePanel(getCurrentUser()), "EMPLOYEES");
        contentPanel.add(new ReportPanel(), "REPORTS");

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(navigationPanel, BorderLayout.EAST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        /*
         * الصفحة الرئيسية هي الصفحة الأولى.
         */
        showPage("HOME", btnHome);

        return mainPanel;
    }

    /**
     * إنشاء الجزء العلوي من لوحة التحكم.
     */
    private JPanel createHeaderPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BACKGROUND);

        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
            )
        );

        JLabel title = new JLabel("لوحة تحكم المدير");
        title.setFont(UIUtils.TITLE.deriveFont(Font.BOLD, 24f));
        title.setForeground(TEXT_COLOR);

        JLabel description = new JLabel(
            "إدارة المطعم والموظفين والتقارير"
        );
        description.setFont(UIUtils.NORMAL.deriveFont(13f));
        description.setForeground(MUTED_TEXT);

        JPanel titlesPanel = new JPanel();
        titlesPanel.setOpaque(false);
        titlesPanel.setLayout(
            new BoxLayout(titlesPanel, BoxLayout.Y_AXIS)
        );

        title.setAlignmentX(Component.RIGHT_ALIGNMENT);
        description.setAlignmentX(Component.RIGHT_ALIGNMENT);

        titlesPanel.add(title);
        titlesPanel.add(Box.createVerticalStrut(5));
        titlesPanel.add(description);

        JLabel userLabel = new JLabel(
            "مرحباً، " + getCurrentUser().getFullName()
        );
        userLabel.setFont(
            UIUtils.NORMAL.deriveFont(Font.BOLD, 14f)
        );
        userLabel.setForeground(PRIMARY_RED);

        panel.add(titlesPanel, BorderLayout.EAST);
        panel.add(userLabel, BorderLayout.WEST);

        return panel;
    }

    /**
     * إنشاء القائمة الجانبية.
     */
    private JPanel createNavigationPanel() {

        JPanel navigation = new JPanel();
        navigation.setLayout(
            new BoxLayout(navigation, BoxLayout.Y_AXIS)
        );

        navigation.setBackground(CARD_BACKGROUND);
        navigation.setPreferredSize(new Dimension(300, 0));
        navigation.setMinimumSize(new Dimension(300, 0));

        navigation.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(18, 16, 18, 16)
            )
        );

        /*
         * عنوان القائمة.
         */
        JLabel menuTitle = new JLabel("القائمة الرئيسية");
        menuTitle.setFont(
            UIUtils.NORMAL.deriveFont(Font.BOLD, 17f)
        );
        menuTitle.setForeground(TEXT_COLOR);
        menuTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuTitle.setHorizontalAlignment(SwingConstants.CENTER);

        navigation.add(menuTitle);
        navigation.add(Box.createVerticalStrut(22));

        /*
         * إنشاء أزرار القائمة.
         */
        btnHome = createNavigationButton("الرئيسية");
        btnMenu = createNavigationButton("إدارة قائمة الطعام");
        btnEmployees = createNavigationButton("إدارة الموظفين");
        btnReports = createNavigationButton("التقارير");
        btnChat = createNavigationButton("المراسلة");

        JButton[] buttons = {
            btnHome,
            btnMenu,
            btnEmployees,
            btnReports,
            btnChat
        };

        for (JButton btn : buttons) {
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        navigation.add(btnHome);
        navigation.add(Box.createVerticalStrut(10));

        navigation.add(btnMenu);
        navigation.add(Box.createVerticalStrut(10));

        navigation.add(btnEmployees);
        navigation.add(Box.createVerticalStrut(10));

        navigation.add(btnReports);
        navigation.add(Box.createVerticalStrut(10));

        navigation.add(btnChat);
        navigation.add(Box.createVerticalStrut(10));


        /*
         * أحداث التنقل وتحديد الزر النشط.
         */
        btnHome.addActionListener(
            e -> showPage("HOME", btnHome)
        );

        btnMenu.addActionListener(
            e -> showPage("MENU", btnMenu)
        );

        btnEmployees.addActionListener(
            e -> showPage("EMPLOYEES", btnEmployees)
        );

        btnReports.addActionListener(
            e -> showPage("REPORTS", btnReports)
        );
        
        btnChat.addActionListener(e -> {
            new ChatFrame(getCurrentUser()).setVisible(true);
        });

        return navigation;
    }

    /**
     * الانتقال إلى صفحة وتحديث لون زر القائمة الجانبية فقط.
     */
    private void showPage(String pageName, JButton selectedButton) {

        cardLayout.show(contentPanel, pageName);

        activeButton = selectedButton;

        JButton[] buttons = {
            btnHome,
            btnMenu,
            btnEmployees,
            btnReports,
            btnChat
        };

        /*
         * إعادة الأزرار غير النشطة إلى اللون الطبيعي.
         */
        for (JButton button : buttons) {

            button.setBackground(PRIMARY_RED);

            button.setBorder(
                BorderFactory.createEmptyBorder(11, 16, 11, 16)
            );
        }

        /*
         * تمييز زر الصفحة الحالية.
         */
        activeButton.setBackground(DARK_RED);

        activeButton.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(110, 15, 15), 2
                ),
                BorderFactory.createEmptyBorder(9, 14, 9, 14)
            )
        );
    }

    /**
     * إنشاء الصفحة الرئيسية.
     */
    private JPanel createHomePanel() {

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BACKGROUND);

        JPanel welcomeCard = createWhiteCard();
        welcomeCard.setLayout(new BorderLayout());

        JLabel welcomeTitle = new JLabel(
            "مرحباً بك في نظام إدارة المطعم"
        );
        welcomeTitle.setFont(
            UIUtils.TITLE.deriveFont(Font.BOLD, 22f)
        );
        welcomeTitle.setForeground(TEXT_COLOR);

        JLabel welcomeText = new JLabel(
            "يمكنك إدارة قائمة الطعام والموظفين وعرض تقارير المبيعات من لوحة التحكم."
        );
        welcomeText.setFont(UIUtils.NORMAL);
        welcomeText.setForeground(MUTED_TEXT);

        JPanel welcomeTextPanel = new JPanel();
        welcomeTextPanel.setOpaque(false);
        welcomeTextPanel.setLayout(
            new BoxLayout(welcomeTextPanel, BoxLayout.Y_AXIS)
        );

        welcomeTitle.setAlignmentX(Component.RIGHT_ALIGNMENT);
        welcomeText.setAlignmentX(Component.RIGHT_ALIGNMENT);

        welcomeTextPanel.add(welcomeTitle);
        welcomeTextPanel.add(Box.createVerticalStrut(8));
        welcomeTextPanel.add(welcomeText);

        welcomeCard.add(welcomeTextPanel, BorderLayout.CENTER);

        /*
         * البطاقات الرئيسية.
         */
        JPanel cardsPanel = new JPanel(
            new GridLayout(1, 3, 15, 15)
        );
        cardsPanel.setOpaque(false);

        cardsPanel.add(
            createFeatureCard(
                "قائمة الطعام",
                "إضافة وتعديل وحذف الأصناف",
                "فتح إدارة القائمة",
                "MENU"
            )
        );

        cardsPanel.add(
            createFeatureCard(
                "الموظفون",
                "إدارة حسابات وصلاحيات الموظفين",
                "فتح إدارة الموظفين",
                "EMPLOYEES"
            )
        );

        cardsPanel.add(
            createFeatureCard(
                "التقارير",
                "متابعة الطلبات والمبيعات",
                "عرض التقارير",
                "REPORTS"
            )
        );

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 0, 0, 0)
        );

        centerPanel.add(cardsPanel, BorderLayout.NORTH);

        panel.add(welcomeCard, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    /**
     * إنشاء بطاقة لقسم من أقسام النظام.
     */
    private JPanel createFeatureCard(
            String title,
            String description,
            String buttonText,
            String pageName) {

        JPanel card = createWhiteCard();
        card.setLayout(new BorderLayout(10, 15));

        JPanel accent = new JPanel();
        accent.setBackground(PRIMARY_RED);
        accent.setPreferredSize(new Dimension(0, 5));

        JLabel titleLabel = new JLabel(
            title,
            SwingConstants.RIGHT
        );
        titleLabel.setFont(
            UIUtils.NORMAL.deriveFont(Font.BOLD, 18f)
        );
        titleLabel.setForeground(TEXT_COLOR);

        JLabel descriptionLabel = new JLabel(
            "<html><div style='text-align:right;'>"
                + description +
            "</div></html>",
            SwingConstants.RIGHT
        );
        descriptionLabel.setFont(
            UIUtils.NORMAL.deriveFont(13f)
        );
        descriptionLabel.setForeground(MUTED_TEXT);

        JPanel information = new JPanel();
        information.setOpaque(false);
        information.setLayout(
            new BoxLayout(information, BoxLayout.Y_AXIS)
        );

        titleLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        descriptionLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        information.add(titleLabel);
        information.add(Box.createVerticalStrut(10));
        information.add(descriptionLabel);

        /*
         * زر البطاقة لا يتأثر بتغيير لون أزرار القائمة.
         */
        JButton openButton = createRedButton(buttonText);

        openButton.addActionListener(
            e -> showPage(pageName, getNavigationButton(pageName))
        );

        card.add(accent, BorderLayout.NORTH);
        card.add(information, BorderLayout.CENTER);
        card.add(openButton, BorderLayout.SOUTH);

        return card;
    }

    /**
     * الحصول على زر القائمة المرتبط باسم الصفحة.
     */
    private JButton getNavigationButton(String pageName) {

        switch (pageName) {

            case "MENU":
                return btnMenu;

            case "EMPLOYEES":
                return btnEmployees;

            case "REPORTS":
                return btnReports;

            default:
                return btnHome;
        }
    }

    /**
     * إنشاء بطاقة بيضاء.
     */
    private JPanel createWhiteCard() {

        JPanel panel = new JPanel();
        panel.setBackground(CARD_BACKGROUND);

        Border outside = BorderFactory.createLineBorder(
            BORDER_COLOR, 1, true
        );

        Border inside = BorderFactory.createEmptyBorder(
            20, 20, 20, 20
        );

        panel.setBorder(
            BorderFactory.createCompoundBorder(outside, inside)
        );

        return panel;
    }

    /**
     * إنشاء زر القائمة الجانبية.
     */
    private JButton createNavigationButton(String text) {

        JButton button = createRedButton(text);

        button.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 45)
        );

        button.setPreferredSize(
            new Dimension(190, 45)
        );

        button.setHorizontalAlignment(SwingConstants.CENTER);

        return button;
    }

    /**
     * إنشاء زر أحمر.
     * يستخدم لأزرار القائمة وأزرار البطاقات.
     */
    private JButton createRedButton(String text) {

        JButton button = new JButton(text);

        button.setFont(
            UIUtils.NORMAL.deriveFont(Font.BOLD, 14f)
        );

        button.setBackground(PRIMARY_RED);
        button.setForeground(Color.WHITE);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
            BorderFactory.createEmptyBorder(11, 16, 11, 16)
        );

        /*
         * تأثير المرور بالماوس:
         * أزرار القائمة النشطة لا يتغير لونها.
         * أما الأزرار الأخرى فتظهر بلون داكن مؤقتاً.
         */
        button.addMouseListener(
            new MouseAdapter() {

                @Override
                public void mouseEntered(MouseEvent e) {

                    if (button != activeButton) {
                        button.setBackground(DARK_RED);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {

                    if (button != activeButton) {
                        button.setBackground(PRIMARY_RED);
                    }
                }
            }
        );

        return button;
    }
}
