
package com.restaurant.gui;

import com.restaurant.dao.UserDao;
import com.restaurant.exception.DatabaseException;
import com.restaurant.model.ChatMessage;
import com.restaurant.model.User;
import com.restaurant.service.MessageService;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

import java.util.HashMap;
import java.util.Map;

public class ChatFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String GROUP_CHAT = "المحادثة الجماعية";

    private static final Color BACKGROUND = new Color(245, 247, 250);
    private static final Color PRIMARY = new Color(178, 34, 34);
    private static final Color DARK_RED = new Color(145, 25, 25);
    private static final Color TEXT_COLOR = new Color(35, 40, 50);

    private final User currentUser;

    private final MessageService messageService;
    private final UserDao userDao;

    private JList<Object> lstUsers;
    private DefaultListModel<Object> usersModel;
    
    // عدد الرسائل الخاصة غير المقروءة لكل مستخدم
    private final Map<Integer, Integer> unreadCounts = new HashMap<>();

    // عدد الرسائل الجماعية غير المقروءة
    private int groupUnreadCount = 0;
    
    private JTextArea txtMessages;
    private JTextField txtMessage;
    private JButton btnSend;

    private javax.swing.Timer refreshTimer;

    public ChatFrame(User currentUser) {

        super("نظام المراسلة");

        this.currentUser = currentUser;

        this.messageService = new MessageService();
        this.userDao = new UserDao();

        setUndecorated(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(true);

        setLayout(new BorderLayout());

        add(buildTitleBar(), BorderLayout.NORTH);
        buildInterface();

        setSize(750, 550);
        setLocationRelativeTo(null);
        loadUsers();
        refreshMessages();

        // تحديث الرسائل تلقائياً كل 3 ثوانٍ.
        refreshTimer = new javax.swing.Timer(
                3000,
                e -> refreshMessages()
        );

        refreshTimer.start();

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosed(WindowEvent e) {
                refreshTimer.stop();
            }
        });
    }

    /**
     * إنشاء واجهة المراسلة.
     */
    private void buildInterface() {

    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    mainPanel.setBackground(BACKGROUND);
    mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
    );

    // العنوان العلوي
    JPanel topPanel = new JPanel(new BorderLayout());
    topPanel.setBackground(Color.WHITE);
    topPanel.setBorder(
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
    );

    JLabel title = new JLabel("المراسلة");
    title.setFont(UIUtils.TITLE.deriveFont(Font.BOLD, 21f));
    title.setForeground(TEXT_COLOR);

    topPanel.add(title, BorderLayout.LINE_START);

    // قائمة المحادثات الجانبية
    setupUsersList();

    JScrollPane usersScrollPane = new JScrollPane(lstUsers);
    usersScrollPane.setPreferredSize(new Dimension(300, 0));
    usersScrollPane.setBorder(
            BorderFactory.createLineBorder(
                    new Color(215, 220, 228)
            )
    );

    // منطقة عرض الرسائل
    txtMessages = new JTextArea();
    txtMessages.setEditable(false);
    txtMessages.setLineWrap(true);
    txtMessages.setWrapStyleWord(true);
    txtMessages.setFont(UIUtils.NORMAL.deriveFont(14f));
    txtMessages.setForeground(TEXT_COLOR);
    txtMessages.setBackground(Color.WHITE);
    txtMessages.setBorder(
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
    );

    JScrollPane scrollPane = new JScrollPane(txtMessages);
    scrollPane.setBorder(
            BorderFactory.createLineBorder(
                    new Color(215, 220, 228)
            )
    );

    // الجزء الأوسط: قائمة المحادثات والرسائل
    JPanel centerPanel = new JPanel(new BorderLayout(10, 0));
    centerPanel.setBackground(BACKGROUND);

    centerPanel.add(usersScrollPane, BorderLayout.LINE_START);
    centerPanel.add(scrollPane, BorderLayout.CENTER);

    // الجزء السفلي: كتابة وإرسال الرسالة
    JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
    bottomPanel.setBackground(BACKGROUND);

    txtMessage = new JTextField();
    txtMessage.setFont(UIUtils.NORMAL);
    txtMessage.setPreferredSize(new Dimension(100, 42));

    btnSend = createButton("إرسال");

    bottomPanel.add(txtMessage, BorderLayout.CENTER);
    bottomPanel.add(btnSend, BorderLayout.LINE_END);

    mainPanel.add(topPanel, BorderLayout.NORTH);
    mainPanel.add(centerPanel, BorderLayout.CENTER);
    mainPanel.add(bottomPanel, BorderLayout.SOUTH);

    add(mainPanel);

    UIUtils.applyRTL(getContentPane());

    // عند اختيار محادثة
    lstUsers.addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) {
            refreshMessages();
        }
    });

    // إرسال الرسالة
    btnSend.addActionListener(e -> sendMessage());

    // الإرسال باستخدام Enter
    txtMessage.addActionListener(e -> sendMessage());
}

    /**
     * تحميل المستخدمين النشطين.
     */
    private void loadUsers() {

    try {

        // تفريغ القائمة القديمة
        usersModel.clear();

        // إضافة المحادثة الجماعية أولاً
        usersModel.addElement(GROUP_CHAT);

        // جلب المستخدمين من قاعدة البيانات
        List<User> users = userDao.findAll();

        for (User user : users) {

            // عدم إظهار المستخدم الحالي
            if (user.getId() != currentUser.getId()) {
                usersModel.addElement(user);
            }
        }

        // اختيار المحادثة الجماعية تلقائياً
        if (!usersModel.isEmpty()) {
            lstUsers.setSelectedIndex(0);
        }

    } catch (DatabaseException ex) {

        UIUtils.error(this, ex.getMessage());
    }
}

    /**
     * إرسال رسالة جماعية أو خاصة.
     */
    private void sendMessage() {

    String text = txtMessage.getText().trim();

    if (text.isEmpty()) {
        return;
    }

    // الحصول على المحادثة المحددة
    Object selected = lstUsers.getSelectedValue();

    if (selected == null) {
        UIUtils.error(this, "يرجى اختيار محادثة.");
        return;
    }

    Integer recipientId = null;

    if (selected instanceof User) {

        User recipient = (User) selected;
        recipientId = recipient.getId();

    } else if (!GROUP_CHAT.equals(selected)) {

        UIUtils.error(this, "يرجى اختيار محادثة صحيحة.");
        return;
    }

    try {

        messageService.sendMessage(
                currentUser.getId(),
                recipientId,
                text
        );

        txtMessage.setText("");

        refreshMessages();

    } catch (DatabaseException | IllegalArgumentException ex) {

        UIUtils.error(this, ex.getMessage());
    }
}

    /**
     * تحديث الرسائل المعروضة.
     */
    private void refreshMessages() {

    if (lstUsers == null || txtMessages == null) {
        return;
    }

    Object selected = lstUsers.getSelectedValue();

    if (selected == null) {
        return;
    }

    try {

        List<ChatMessage> messages;
        Integer otherUserId = null;

        if (GROUP_CHAT.equals(selected)) {

            messages = messageService.getGroupMessages();

        } else if (selected instanceof User) {

            User recipient = (User) selected;

            otherUserId = recipient.getId();

            messages = messageService.getPrivateMessages(
                    currentUser.getId(),
                    recipient.getId()
            );

        } else {
            return;
        }

        // تسجيل الرسائل الواردة كمقروءة
        messageService.markAsRead(
                currentUser.getId(),
                otherUserId
        );

        StringBuilder content = new StringBuilder();

        for (ChatMessage message : messages) {

            content.append(message.getSenderName())
                    .append("  |  ")
                    .append(message.getSentAt())
                    .append("\n");

            content.append(message.getText())
                    .append("\n\n");
        }

        String newContent = content.toString();

        if (!txtMessages.getText().equals(newContent)) {

            txtMessages.setText(newContent);

            txtMessages.setCaretPosition(
                    txtMessages.getDocument().getLength()
            );
        }

        // تحديث أعداد الرسائل غير المقروءة
        refreshUnreadCounts();

    } catch (DatabaseException ex) {

        UIUtils.error(this, ex.getMessage());
    }
}

    /**
     * إنشاء زر الإرسال.
     */
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(
                UIUtils.NORMAL.deriveFont(Font.BOLD, 14f)
        );

        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
                BorderFactory.createEmptyBorder(10, 22, 10, 22)
        );

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(DARK_RED);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(PRIMARY);
            }
        });

        return button;
    }
    

/**
 * تصميم قائمة المحادثات وإظهار عدد الرسائل غير المقروءة.
 */
private void setupUsersList() {

    usersModel = new DefaultListModel<>();
    lstUsers = new JList<>(usersModel);

    lstUsers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    lstUsers.setFont(UIUtils.NORMAL.deriveFont(14f));
    lstUsers.setFixedCellHeight(55);
    lstUsers.setBackground(Color.WHITE);
    lstUsers.setBorder(
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
    );

    lstUsers.setCellRenderer(new DefaultListCellRenderer() {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(
                JList<?> list,
                Object value,
                int index,
                boolean isSelected,
                boolean cellHasFocus) {

            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus
            );

            String name;
            int unread = 0;

            if (value instanceof User) {

                User user = (User) value;
                name = user.getFullName();

                unread = unreadCounts.getOrDefault(user.getId(), 0);

            } else {

                name = GROUP_CHAT;
                unread = groupUnreadCount;
            }

            label.setText(
                    unread > 0
                            ? name + "                         ● " + unread
                            : name
            );

            label.setBorder(
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
            );

            label.setHorizontalAlignment(SwingConstants.RIGHT);

            if (isSelected) {
                label.setBackground(new Color(255, 232, 232));
                label.setForeground(PRIMARY);
            } else {
                label.setBackground(Color.WHITE);
                label.setForeground(TEXT_COLOR);
            }

            if (unread > 0) {
                label.setFont(
                        UIUtils.NORMAL.deriveFont(Font.BOLD, 14f)
                );
            }

            return label;
        }
    });
}

/**
 * تحديث أعداد الرسائل غير المقروءة لكل محادثة.
 */
private void refreshUnreadCounts() {

    try {

        // تحديث عدد الرسائل الجماعية غير المقروءة
        groupUnreadCount = messageService.getUnreadGroupCount(
                currentUser.getId()
        );

        // تحديث عدد الرسائل الخاصة لكل مستخدم
        for (int i = 0; i < usersModel.size(); i++) {

            Object item = usersModel.getElementAt(i);

            if (item instanceof User) {

                User user = (User) item;

                int count = messageService.getUnreadCount(
                        currentUser.getId(),
                        user.getId()
                );

                unreadCounts.put(user.getId(), count);
            }
        }

        // إعادة رسم القائمة لإظهار الأعداد الجديدة
        lstUsers.repaint();

    } catch (DatabaseException ex) {

        UIUtils.error(this, ex.getMessage());
    }
}


/**
 * إنشاء شريط عنوان مخصص للنافذة.
 */
private JPanel buildTitleBar() {

    JPanel titleBar = new JPanel(new BorderLayout());
//    titleBar.setBackground(UIUtils.PRIMARY);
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
//    styleWindowButton(maximizeButton, UIUtils.PRIMARY);
//    styleWindowButton(minimizeButton, UIUtils.PRIMARY);
    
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
