package com.restaurant.gui;

import com.restaurant.exception.DatabaseException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.*;
import com.restaurant.model.MenuItem;
import com.restaurant.service.MenuService;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** حالات الاستخدام 2 إلى 5: إنشاء طلب، إضافة صنف، حذف صنف، الدفع. */
public class OrderFrame extends BaseFrame {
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
        menuModel = new DefaultListModel<>();
        lstMenu = new JList<>(menuModel);
        lstMenu.setFont(UIUtils.NORMAL);
        lstMenu.setFixedCellHeight(30);
        spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        orderModel = UIUtils.readOnlyModel("الصنف", "الكمية", "سعر الوحدة", "المجموع");
        tblOrder = UIUtils.table(orderModel);
        lblTotal = new JLabel("الإجمالي: 0.00 د.ل");
        lblTotal.setFont(UIUtils.TITLE);
        lblTotal.setForeground(UIUtils.PRIMARY);
        lblOrderStatus = new JLabel();

        // قائمة الطعام
        JPanel menuSide = new JPanel(new BorderLayout(5, 5));
        menuSide.setBorder(BorderFactory.createTitledBorder("قائمة الطعام"));
        menuSide.setPreferredSize(new Dimension(380, 0));
        menuSide.add(new JScrollPane(lstMenu), BorderLayout.CENTER);
        JPanel addPanel = new JPanel(new FlowLayout());
        addPanel.add(new JLabel("الكمية:"));
        addPanel.add(spnQty);
        JButton btnAdd = UIUtils.button("إضافة إلى الطلب");
        addPanel.add(btnAdd);
        menuSide.add(addPanel, BorderLayout.SOUTH);

        // الطلب الحالي
        JPanel orderSide = new JPanel(new BorderLayout(5, 5));
        orderSide.setBorder(BorderFactory.createTitledBorder("الطلب الحالي"));
        orderSide.add(lblOrderStatus, BorderLayout.NORTH);
        orderSide.add(new JScrollPane(tblOrder), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING));
        JButton btnRemove = UIUtils.button("حذف الصنف");
        JButton btnNew = UIUtils.button("طلب جديد");
        JButton btnPay = UIUtils.button("الدفع");
        actions.add(btnRemove); actions.add(btnNew); actions.add(btnPay);
        bottom.add(actions, BorderLayout.LINE_START);
        bottom.add(lblTotal, BorderLayout.LINE_END);
        orderSide.add(bottom, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(menuSide, BorderLayout.LINE_START);
        content.add(orderSide, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addItem());
        lstMenu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) addItem();
            }
        });
        btnRemove.addActionListener(e -> removeItem());
        btnNew.addActionListener(e -> {
            if (currentOrder.isEmpty() || UIUtils.confirm(this, "هل تريد إلغاء الطلب الحالي؟")) newOrder();
        });
        btnPay.addActionListener(e -> pay());
        return content;
    }

    private void loadMenu() {
        try {
            menuModel.clear();
            for (MenuItem m : menuService.getAvailableMenu()) menuModel.addElement(m);
        } catch (DatabaseException ex) {
            UIUtils.error(this, ex.getMessage());
        }
    }

    /** حالة الاستخدام 2: إنشاء طلب جديد فارغ. */
    private void newOrder() {
        currentOrder = new Order(getCurrentUser());
        lblOrderStatus.setText("  طلب جديد بواسطة: " + getCurrentUser().getFullName());
        refreshOrder();
    }

    /** حالة الاستخدام 3: إضافة صنف إلى الطلب. */
    private void addItem() {
        try {
            currentOrder.addItem(lstMenu.getSelectedValue(), (Integer) spnQty.getValue());
            spnQty.setValue(1);
            refreshOrder();
        } catch (ValidationException ex) {
            UIUtils.error(this, ex.getMessage());
        }
    }

    /** حالة الاستخدام 4: حذف صنف من الطلب. */
    private void removeItem() {
        try {
            currentOrder.removeItem(tblOrder.getSelectedRow());
            refreshOrder();
        } catch (ValidationException ex) {
            UIUtils.error(this, ex.getMessage());
        }
    }

    /** حالتا الاستخدام 5 و 6: الدفع ثم إنشاء الإيصال. */
    private void pay() {
        try {
            currentOrder.validate();
        } catch (ValidationException ex) {
            UIUtils.error(this, ex.getMessage());
            return;
        }
        PaymentDialog dialog = new PaymentDialog(this, currentOrder);
        dialog.setVisible(true);
        Receipt receipt = dialog.getReceipt();
        if (receipt != null) {
            new ReceiptDialog(this, receipt).setVisible(true);
            newOrder();
        }
    }

    private void refreshOrder() {
        orderModel.setRowCount(0);
        for (OrderItem line : currentOrder.getItems()) {
            orderModel.addRow(new Object[]{
                    line.getMenuItem().getDisplayName(), line.getQuantity(),
                    String.format("%.2f", line.getUnitPrice()),
                    String.format("%.2f", line.getSubtotal())});
        }
        lblTotal.setText(String.format("الإجمالي: %.2f د.ل  ", currentOrder.getTotal()));
    }
}
