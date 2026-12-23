
package com.restaurant.gui;

import com.restaurant.exception.DatabaseException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.Receipt;
import com.restaurant.model.User;
import com.restaurant.service.MenuService;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * حالات الاستخدام 2 إلى 5:
 * إنشاء طلب، إضافة صنف، حذف صنف، الدفع.
 */
public class OrderFrame extends BaseFrame {

    private static final long serialVersionUID = 1L;

    /*
     * ألوان الواجهة.
     */
    private static final Color BUTTON_RED = new Color(178, 34, 34);
    private static final Color BUTTON_RED_HOVER = new Color(145, 25, 25);

    private static final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color CARD_SELECTED = new Color(255, 232, 232);

    private static final Color TEXT_COLOR = new Color(35, 40, 50);
    private static final Color MUTED_TEXT = new Color(100, 110, 125);
    private static final Color BORDER_COLOR = new Color(215, 220, 228);

    private MenuService menuService;
    private Order currentOrder;

    private DefaultListModel<MenuItem> menuModel;
    private JList<MenuItem> lstMenu;

    private JSpinner spnQty;

    private DefaultTableModel orderModel;
    private JTable tblOrder;

    private JLabel lblTotal;
    private JLabel lblOrderStatus;

    public OrderFrame(User employee) {
        super("نظام إدارة المطعم - الطلبات", employee);

        loadMenu();
        newOrder();
    }

    @Override
    protected JComponent buildContent() {

        menuService = new MenuService();

        /*
         * إنشاء نموذج قائمة الطعام.
         */
        menuModel = new DefaultListModel<>();

        /*
         * إنشاء قائمة الأصناف.
         */
        lstMenu = new JList<>(menuModel);

        lstMenu.setCellRenderer(new MenuItemCardRenderer());

        lstMenu.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        lstMenu.setVisibleRowCount(-1);

        lstMenu.setFixedCellWidth(175);
        lstMenu.setFixedCellHeight(120);

        lstMenu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstMenu.setBackground(BACKGROUND_COLOR);

        lstMenu.setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        );

        /*
         * حقل تحديد الكمية.
         * استخدام الأرقام الإنجليزية.
         */
        spnQty = new JSpinner(
                new SpinnerNumberModel(1, 1, 50, 1)
        );

        spnQty.setFont(UIUtils.NORMAL);
        spnQty.setPreferredSize(new Dimension(75, 38));

        JSpinner.NumberEditor qtyEditor =
                new JSpinner.NumberEditor(spnQty, "0");

        qtyEditor.getFormat().setDecimalFormatSymbols(
                DecimalFormatSymbols.getInstance(Locale.ROOT)
        );

        spnQty.setEditor(qtyEditor);

        /*
         * جدول الطلب الحالي.
         */
        orderModel = UIUtils.readOnlyModel(
                "الصنف",
                "الكمية",
                "سعر الوحدة",
                "المجموع"
        );

        tblOrder = UIUtils.table(orderModel);

        tblOrder.setRowHeight(34);
        tblOrder.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        /*
         * توسيط عناوين الأعمدة.
         */
        DefaultTableCellRenderer headerRenderer =
                (DefaultTableCellRenderer)
                        tblOrder.getTableHeader().getDefaultRenderer();

        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        /*
         * توسيط محتوى جميع خلايا الجدول.
         */
        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < tblOrder.getColumnCount(); i++) {

            tblOrder.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        /*
         * توسيط عناوين الأعمدة عمودياً وأفقياً.
         */
        tblOrder.getTableHeader().setFont(
                UIUtils.NORMAL.deriveFont(Font.BOLD, 13f)
        );

        tblOrder.getTableHeader().setPreferredSize(
                new Dimension(0, 38)
        );

        /*
         * إجمالي الطلب.
         */
        lblTotal = new JLabel("الإجمالي: 0.00 د.ل");

        lblTotal.setFont(UIUtils.TITLE);
        lblTotal.setForeground(BUTTON_RED);

        lblTotal.setBorder(
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        );

        /*
         * حالة الطلب.
         */
        lblOrderStatus = new JLabel();

        lblOrderStatus.setFont(
                UIUtils.NORMAL.deriveFont(Font.BOLD, 15f)
        );

        lblOrderStatus.setForeground(TEXT_COLOR);

        lblOrderStatus.setBorder(
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        );

        /*
         * لوحة قائمة الطعام.
         */
        JPanel menuSide = createCardPanel();

        menuSide.setLayout(new BorderLayout(8, 8));
        menuSide.setPreferredSize(new Dimension(470, 0));

        /*
         * عنوان قائمة الطعام.
         */
        JPanel menuHeader = new JPanel(new BorderLayout());

        menuHeader.setOpaque(false);

        menuHeader.setBorder(
                BorderFactory.createEmptyBorder(2, 5, 8, 5)
        );

        JLabel menuTitle = new JLabel("قائمة الطعام");

        menuTitle.setFont(
                UIUtils.TITLE.deriveFont(Font.BOLD, 20f)
        );

        menuTitle.setForeground(TEXT_COLOR);

        JLabel menuHint = new JLabel(
                "اختر الصنف المطلوب من البطاقات"
        );

        menuHint.setFont(
                UIUtils.NORMAL.deriveFont(12f)
        );

        menuHint.setForeground(MUTED_TEXT);

        JPanel menuTitlePanel = new JPanel();

        menuTitlePanel.setOpaque(false);

        menuTitlePanel.setLayout(
                new BoxLayout(menuTitlePanel, BoxLayout.Y_AXIS)
        );

        menuTitle.setAlignmentX(Component.RIGHT_ALIGNMENT);
        menuHint.setAlignmentX(Component.RIGHT_ALIGNMENT);

        menuTitlePanel.add(menuTitle);
        menuTitlePanel.add(Box.createVerticalStrut(4));
        menuTitlePanel.add(menuHint);

     // زر فتح نظام المراسلة
        JButton btnChat = createRedButton("المراسلة");

        btnChat.addActionListener(e -> {
            new ChatFrame(getCurrentUser()).setVisible(true);
        });

        // إضافة العنوان والزر إلى رأس قائمة الطعام
        menuHeader.add(menuTitlePanel, BorderLayout.LINE_START);
        menuHeader.add(btnChat, BorderLayout.LINE_END);

        /*
         * شريط تمرير بطاقات الطعام.
         */
        JScrollPane menuScrollPane = new JScrollPane(lstMenu);

        menuScrollPane.setBorder(
                BorderFactory.createLineBorder(BORDER_COLOR)
        );

        menuScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        /*
         * لوحة الكمية وزر الإضافة.
         */
        JPanel addPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 8)
        );

        addPanel.setBackground(CARD_BACKGROUND);

        JLabel quantityLabel = new JLabel("الكمية:");

        quantityLabel.setFont(
                UIUtils.NORMAL.deriveFont(Font.BOLD)
        );

        quantityLabel.setForeground(TEXT_COLOR);

        JButton btnAdd = createRedButton("إضافة إلى الطلب");

        addPanel.add(quantityLabel);
        addPanel.add(spnQty);
        addPanel.add(btnAdd);

        menuSide.add(menuHeader, BorderLayout.NORTH);
        menuSide.add(menuScrollPane, BorderLayout.CENTER);
        menuSide.add(addPanel, BorderLayout.SOUTH);

        /*
         * لوحة الطلب الحالي.
         */
        JPanel orderSide = createCardPanel();

        orderSide.setLayout(new BorderLayout(8, 8));

        /*
         * عنوان الطلب الحالي.
         */
        JPanel orderHeader = new JPanel(new BorderLayout());

        orderHeader.setOpaque(false);

        orderHeader.setBorder(
                BorderFactory.createEmptyBorder(2, 5, 8, 5)
        );

        JLabel orderTitle = new JLabel("الطلب الحالي");

        orderTitle.setFont(
                UIUtils.TITLE.deriveFont(Font.BOLD, 20f)
        );

        orderTitle.setForeground(TEXT_COLOR);

        orderHeader.add(orderTitle, BorderLayout.LINE_START);
        orderHeader.add(lblOrderStatus, BorderLayout.LINE_END);

        /*
         * شريط تمرير جدول الطلب.
         */
        JScrollPane orderScrollPane = new JScrollPane(tblOrder);

        orderScrollPane.setBorder(
                BorderFactory.createLineBorder(BORDER_COLOR)
        );

        /*
         * الجزء السفلي من الطلب.
         */
        JPanel bottom = new JPanel(new BorderLayout(10, 10));

        bottom.setBackground(CARD_BACKGROUND);

        bottom.setBorder(
                BorderFactory.createEmptyBorder(10, 0, 0, 0)
        );

        /*
         * أزرار العمليات.
         */
        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEADING, 8, 0)
        );

        actions.setBackground(CARD_BACKGROUND);

        JButton btnRemove = createRedButton("حذف الصنف");
        JButton btnNew = createRedButton("طلب جديد");
        JButton btnPay = createRedButton("الدفع");

        actions.add(btnRemove);
        actions.add(btnNew);
        actions.add(btnPay);

        bottom.add(actions, BorderLayout.LINE_START);
        bottom.add(lblTotal, BorderLayout.LINE_END);

        orderSide.add(orderHeader, BorderLayout.NORTH);
        orderSide.add(orderScrollPane, BorderLayout.CENTER);
        orderSide.add(bottom, BorderLayout.SOUTH);

        /*
         * اللوحة الرئيسية.
         */
        JPanel content = new JPanel(new BorderLayout(14, 14));

        content.setBackground(BACKGROUND_COLOR);

        content.setBorder(
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        );

        content.add(menuSide, BorderLayout.LINE_START);
        content.add(orderSide, BorderLayout.CENTER);

        /*
         * إضافة الصنف إلى الطلب.
         */
        btnAdd.addActionListener(e -> addItem());

        /*
         * إضافة الصنف عند النقر المزدوج على البطاقة.
         */
        lstMenu.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2) {
                    addItem();
                }
            }
        });

        /*
         * حذف الصنف من الطلب.
         */
        btnRemove.addActionListener(e -> removeItem());

        /*
         * إنشاء طلب جديد.
         */
        btnNew.addActionListener(e -> {

            if (currentOrder.isEmpty()
                    || UIUtils.confirm(
                            this,
                            "هل تريد إلغاء الطلب الحالي؟"
                    )) {

                newOrder();
            }
        });

        /*
         * إتمام الدفع.
         */
        btnPay.addActionListener(e -> pay());

        return content;
    }

    
    /**
     * إنشاء لوحة بيضاء على شكل بطاقة.
     */
    private JPanel createCardPanel() {

        JPanel panel = new JPanel();

        panel.setBackground(CARD_BACKGROUND);

        Border outsideBorder = BorderFactory.createLineBorder(
                BORDER_COLOR,
                1,
                true
        );

        Border insideBorder = BorderFactory.createEmptyBorder(
                14,
                14,
                14,
                14
        );

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        outsideBorder,
                        insideBorder
                )
        );

        return panel;
    }

    /**
     * إنشاء زر أحمر بخط أبيض.
     */
    private JButton createRedButton(String text) {

        JButton button = new JButton(text);

        button.setFont(
                UIUtils.NORMAL.deriveFont(Font.BOLD, 14f)
        );

        button.setBackground(BUTTON_RED);
        button.setForeground(Color.WHITE);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        10,
                        18,
                        10,
                        18
                )
        );

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (button.isEnabled()) {
                    button.setBackground(BUTTON_RED_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                if (button.isEnabled()) {
                    button.setBackground(BUTTON_RED);
                }
            }
        });

        return button;
    }

    /**
     * تحميل قائمة الطعام من قاعدة البيانات.
     */
    private void loadMenu() {

        try {

            menuModel.clear();

            for (MenuItem menuItem
                    : menuService.getAvailableMenu()) {

                menuModel.addElement(menuItem);
            }

        } catch (DatabaseException ex) {

            UIUtils.error(this, ex.getMessage());
        }
    }

    /**
     * إنشاء طلب جديد فارغ.
     */
    private void newOrder() {

        currentOrder = new Order(getCurrentUser());

        lblOrderStatus.setText(
                "طلب جديد بواسطة: "
                        + getCurrentUser().getFullName()
        );

        lstMenu.clearSelection();

        spnQty.setValue(1);

        refreshOrder();
    }

    /**
     * إضافة صنف إلى الطلب.
     */
    private void addItem() {

        try {

            MenuItem selectedItem = lstMenu.getSelectedValue();

            currentOrder.addItem(
                    selectedItem,
                    (Integer) spnQty.getValue()
            );

            spnQty.setValue(1);

            refreshOrder();

        } catch (ValidationException ex) {

            UIUtils.error(this, ex.getMessage());
        }
    }

    /**
     * حذف صنف من الطلب.
     */
    private void removeItem() {

        try {

            currentOrder.removeItem(
                    tblOrder.getSelectedRow()
            );

            refreshOrder();

        } catch (ValidationException ex) {

            UIUtils.error(this, ex.getMessage());
        }
    }

    /**
     * الدفع ثم إنشاء الإيصال.
     */
    private void pay() {

        try {

            currentOrder.validate();

        } catch (ValidationException ex) {

            UIUtils.error(this, ex.getMessage());
            return;
        }

        PaymentDialog dialog = new PaymentDialog(
                this,
                currentOrder
        );

        dialog.setVisible(true);

        Receipt receipt = dialog.getReceipt();

        if (receipt != null) {

            new ReceiptDialog(
                    this,
                    receipt
            ).setVisible(true);

            newOrder();
        }
    }

    /**
     * تحديث جدول الطلب والإجمالي.
     * استخدام Locale.ROOT لإظهار الأرقام الإنجليزية.
     */
    private void refreshOrder() {

        orderModel.setRowCount(0);

        for (OrderItem line : currentOrder.getItems()) {

            orderModel.addRow(new Object[] {

                    line.getMenuItem().getDisplayName(),

                    String.format(
                            Locale.ROOT,
                            "%d",
                            line.getQuantity()
                    ),

                    String.format(
                            Locale.ROOT,
                            "%.2f",
                            line.getUnitPrice()
                    ),

                    String.format(
                            Locale.ROOT,
                            "%.2f",
                            line.getSubtotal()
                    )
            });
        }

        lblTotal.setText(
                String.format(
                        Locale.ROOT,
                        "الإجمالي: %.2f د.ل",
                        currentOrder.getTotal()
                )
        );
    }

    /**
     * مسؤول عن عرض كل صنف داخل بطاقة مستقلة.
     */
    private static class MenuItemCardRenderer
            extends JPanel
            implements ListCellRenderer<MenuItem> {

        private static final long serialVersionUID = 1L;

        private final JLabel lblName;
        private final JLabel lblCategory;
        private final JLabel lblPrice;

        public MenuItemCardRenderer() {

            setLayout(new BorderLayout(5, 5));

            setBorder(
                    BorderFactory.createEmptyBorder(
                            10,
                            10,
                            10,
                            10
                    )
            );

            /*
             * اسم الصنف.
             */
            lblName = new JLabel(
                    "",
                    SwingConstants.CENTER
            );

            lblName.setFont(
                    UIUtils.NORMAL.deriveFont(
                            Font.BOLD,
                            15f
                    )
            );

            lblName.setForeground(TEXT_COLOR);

            /*
             * تصنيف الصنف.
             */
            lblCategory = new JLabel(
                    "",
                    SwingConstants.CENTER
            );

            lblCategory.setFont(
                    UIUtils.NORMAL.deriveFont(12f)
            );

            lblCategory.setForeground(MUTED_TEXT);

            /*
             * سعر الصنف.
             */
            lblPrice = new JLabel(
                    "",
                    SwingConstants.CENTER
            );

            lblPrice.setFont(
                    UIUtils.NORMAL.deriveFont(
                            Font.BOLD,
                            15f
                    )
            );

            lblPrice.setForeground(BUTTON_RED);

            /*
             * لوحة الاسم والتصنيف.
             */
            JPanel informationPanel = new JPanel();

            informationPanel.setOpaque(false);

            informationPanel.setLayout(
                    new BoxLayout(
                            informationPanel,
                            BoxLayout.Y_AXIS
                    )
            );

            lblName.setAlignmentX(Component.CENTER_ALIGNMENT);
            lblCategory.setAlignmentX(Component.CENTER_ALIGNMENT);

            informationPanel.add(lblName);
            informationPanel.add(Box.createVerticalStrut(7));
            informationPanel.add(lblCategory);

            add(informationPanel, BorderLayout.CENTER);
            add(lblPrice, BorderLayout.SOUTH);

            setComponentOrientation(
                    ComponentOrientation.RIGHT_TO_LEFT
            );
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends MenuItem> list,
                MenuItem item,
                int index,
                boolean isSelected,
                boolean cellHasFocus) {

            if (item != null) {

                lblName.setText(item.getName());

                lblCategory.setText(
                        item.getCategory().toString()
                );

                lblPrice.setText(
                        String.format(
                                Locale.ROOT,
                                "%.2f د.ل",
                                item.getPrice()
                        )
                );
            }

            /*
             * تمييز البطاقة المحددة.
             */
            if (isSelected) {

                setBackground(CARD_SELECTED);

                setBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(
                                        BUTTON_RED,
                                        2,
                                        true
                                ),
                                BorderFactory.createEmptyBorder(
                                        8,
                                        8,
                                        8,
                                        8
                                )
                        )
                );

            } else {

                setBackground(CARD_BACKGROUND);

                setBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(
                                        BORDER_COLOR,
                                        1,
                                        true
                                ),
                                BorderFactory.createEmptyBorder(
                                        9,
                                        9,
                                        9,
                                        9
                                )
                        )
                );
            }

            return this;
        }
    }
}
