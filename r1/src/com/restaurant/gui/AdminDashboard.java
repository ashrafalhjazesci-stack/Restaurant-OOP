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
     * CardLayout للتنقل بين أقسام الإدارة.
     */
    private CardLayout cardLayout;
    private JPanel contentPanel;

    /*
     * أزرار القائمة.
     */
    private JButton btnMenu;
    private JButton btnEmployees;
    private JButton btnReports;

    public AdminDashboard(User admin) {
        super("نظام إدارة المطعم - لوحة المدير", admin);
    }

    @Override
    protected JComponent buildContent() {
        /*
         * اللوحة الرئيسية.
         */
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        /*
         * الجزء العلوي.
         */
        JPanel headerPanel = createHeaderPanel();

        /*
         * القائمة الجانبية.
         */
        JPanel navigationPanel = createNavigationPanel();

        /*
         * منطقة المحتوى.
         */
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BACKGROUND);

        /*
         * الصفحة الرئيسية.
         */
        contentPanel.add(createHomePanel(), "HOME");

        /*
         * إدارة قائمة الطعام.
         */
        contentPanel.add(new MenuPanel(), "MENU");

        /*
         * إدارة الموظفين.
         */
        contentPanel.add(new EmployeePanel(getCurrentUser()), "EMPLOYEES");

        /*
         * التقارير.
         */
        contentPanel.add(new ReportPanel(), "REPORTS");

        /*
         * وضع العناصر داخل الواجهة.
         */
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(navigationPanel, BorderLayout.EAST); // تم التعديل إلى EAST لتناسب الواجهات العربية
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        /*
         * عرض الصفحة الرئيسية أولاً.
         */
        cardLayout.show(contentPanel, "HOME");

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

        /*
         * عنوان لوحة الإدارة.
         */
        JLabel title = new JLabel("لوحة تحكم المدير");
        title.setFont(UIUtils.TITLE.deriveFont(Font.BOLD, 24f));
        title.setForeground(TEXT_COLOR);

        /*
         * وصف صغير.
         */
        JLabel description = new JLabel("إدارة المطعم والموظفين والتقارير");
        description.setFont(UIUtils.NORMAL.deriveFont(13f));
        description.setForeground(MUTED_TEXT);

        JPanel titlesPanel = new JPanel();
        titlesPanel.setOpaque(false);
        titlesPanel.setLayout(new BoxLayout(titlesPanel, BoxLayout.Y_AXIS));

        title.setAlignmentX(Component.RIGHT_ALIGNMENT);
        description.setAlignmentX(Component.RIGHT_ALIGNMENT);

        titlesPanel.add(title);
        titlesPanel.add(Box.createVerticalStrut(5));
        titlesPanel.add(description);

        /*
         * اسم المدير.
         */
        JLabel userLabel = new JLabel("مرحباً، " + getCurrentUser().getFullName());
        userLabel.setFont(UIUtils.NORMAL.deriveFont(Font.BOLD, 14f));
        userLabel.setForeground(PRIMARY_RED);

        panel.add(titlesPanel, BorderLayout.EAST); // محاذاة العنوان لليمين
        panel.add(userLabel, BorderLayout.WEST);     // اسم المستخدم لليسار

        return panel;
    }

    /**
     * إنشاء القائمة الجانبية.
     */
    private JPanel createNavigationPanel() {
        JPanel navigation = new JPanel();
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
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
        menuTitle.setFont(UIUtils.NORMAL.deriveFont(Font.BOLD, 17f));
        menuTitle.setForeground(TEXT_COLOR);
        menuTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuTitle.setHorizontalAlignment(SwingConstants.CENTER);

        navigation.add(menuTitle);
        navigation.add(Box.createVerticalStrut(22));

        /*
         * أزرار القائمة.
         */
        JButton btnHome = createNavigationButton("الرئيسية");
        btnMenu = createNavigationButton("إدارة قائمة الطعام");
        btnEmployees = createNavigationButton("إدارة الموظفين");
        btnReports = createNavigationButton("التقارير");

        JButton[] buttons = {btnHome, btnMenu, btnEmployees, btnReports};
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
        navigation.add(Box.createVerticalGlue());

        /*
         * اسم النظام أسفل القائمة.
         */
        JLabel systemName = new JLabel("Restaurant Management");
        systemName.setFont(UIUtils.NORMAL.deriveFont(11f));
        systemName.setForeground(MUTED_TEXT);
        systemName.setAlignmentX(Component.CENTER_ALIGNMENT);
        systemName.setHorizontalAlignment(SwingConstants.CENTER);

        navigation.add(systemName);

        /*
         * الانتقال بين الصفحات.
         */
        btnHome.addActionListener(e -> cardLayout.show(contentPanel, "HOME"));
        btnMenu.addActionListener(e -> cardLayout.show(contentPanel, "MENU"));
        btnEmployees.addActionListener(e -> cardLayout.show(contentPanel, "EMPLOYEES"));
        btnReports.addActionListener(e -> cardLayout.show(contentPanel, "REPORTS"));

        return navigation;
    }

    /**
     * إنشاء الصفحة الرئيسية.
     */
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BACKGROUND);

        /*
         * الترحيب.
         */
        JPanel welcomeCard = createWhiteCard();
        welcomeCard.setLayout(new BorderLayout());

        JLabel welcomeTitle = new JLabel("مرحباً بك في نظام إدارة المطعم");
        welcomeTitle.setFont(UIUtils.TITLE.deriveFont(Font.BOLD, 22f));
        welcomeTitle.setForeground(TEXT_COLOR);

        JLabel welcomeText = new JLabel(
            "يمكنك إدارة قائمة الطعام والموظفين وعرض تقارير المبيعات من لوحة التحكم."
        );
        welcomeText.setFont(UIUtils.NORMAL);
        welcomeText.setForeground(MUTED_TEXT);

        JPanel welcomeTextPanel = new JPanel();
        welcomeTextPanel.setOpaque(false);
        welcomeTextPanel.setLayout(new BoxLayout(welcomeTextPanel, BoxLayout.Y_AXIS));

        welcomeTitle.setAlignmentX(Component.RIGHT_ALIGNMENT);
        welcomeText.setAlignmentX(Component.RIGHT_ALIGNMENT);

        welcomeTextPanel.add(welcomeTitle);
        welcomeTextPanel.add(Box.createVerticalStrut(8));
        welcomeTextPanel.add(welcomeText);

        welcomeCard.add(welcomeTextPanel, BorderLayout.CENTER);

        /*
         * البطاقات الرئيسية.
         */
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 15, 15));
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
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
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

        /*
         * شريط أحمر أعلى البطاقة.
         */
        JPanel accent = new JPanel();
        accent.setBackground(PRIMARY_RED);
        accent.setPreferredSize(new Dimension(0, 5));

        /*
         * عنوان البطاقة.
         */
        JLabel titleLabel = new JLabel(title, SwingConstants.RIGHT);
        titleLabel.setFont(UIUtils.NORMAL.deriveFont(Font.BOLD, 18f));
        titleLabel.setForeground(TEXT_COLOR);

        /*
         * الوصف.
         */
        JLabel descriptionLabel = new JLabel(
            "<html><div style='text-align:right;'>" + description + "</div></html>",
            SwingConstants.RIGHT
        );
        descriptionLabel.setFont(UIUtils.NORMAL.deriveFont(13f));
        descriptionLabel.setForeground(MUTED_TEXT);

        JPanel information = new JPanel();
        information.setOpaque(false);
        information.setLayout(new BoxLayout(information, BoxLayout.Y_AXIS));

        titleLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        descriptionLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        information.add(titleLabel);
        information.add(Box.createVerticalStrut(10));
        information.add(descriptionLabel);

        /*
         * زر البطاقة.
         */
        JButton openButton = createRedButton(buttonText);
        openButton.addActionListener(e -> cardLayout.show(contentPanel, pageName));

        card.add(accent, BorderLayout.NORTH);
        card.add(information, BorderLayout.CENTER);
        card.add(openButton, BorderLayout.SOUTH);

        return card;
    }

    /**
     * إنشاء بطاقة بيضاء.
     */
    private JPanel createWhiteCard() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BACKGROUND);

        Border outside = BorderFactory.createLineBorder(BORDER_COLOR, 1, true);
        Border inside = BorderFactory.createEmptyBorder(20, 20, 20, 20);

        panel.setBorder(BorderFactory.createCompoundBorder(outside, inside));
        return panel;
    }

    /**
     * زر القائمة الجانبية.
     */
    private JButton createNavigationButton(String text) {
        JButton button = createRedButton(text);

        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setPreferredSize(new Dimension(190, 45));
        button.setHorizontalAlignment(SwingConstants.CENTER); // جعل النص في المنتصف ليتناسب مع القائمة الجانبية

        return button;
    }

    /**
     * إنشاء زر أحمر احترافي.
     */
    private JButton createRedButton(String text) {
        JButton button = new JButton(text);

        button.setFont(UIUtils.NORMAL.deriveFont(Font.BOLD, 14f));
        button.setBackground(PRIMARY_RED);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));

        /*
         * Hover.
         */
        button.addMouseListener(
            new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (button.isEnabled()) {
                        button.setBackground(DARK_RED);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (button.isEnabled()) {
                        button.setBackground(PRIMARY_RED);
                    }
                }
            }
        );

        return button;
    }
}