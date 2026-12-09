
package com.restaurant.gui;

import com.restaurant.exception.DatabaseException;
import com.restaurant.exception.PaymentException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.*;
import com.restaurant.service.OrderService;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** حالة الاستخدام 5: الدفع (نقدي أو بطاقة). */
public class PaymentDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private static final Color BUTTON_RED = new Color(178, 34, 34);
    private static final Color BUTTON_DARK_RED = new Color(145, 25, 25);

    private final Order order;
    private final OrderService orderService = new OrderService();
    private final JComboBox<PaymentMethod> cmbMethod =
            new JComboBox<>(PaymentMethod.values());

    private final JLabel lblInput = new JLabel("المبلغ المستلم:");
    private final JTextField txtInput = new JTextField(16);

    private Receipt receipt;

    public PaymentDialog(Frame owner, Order order) {
        super(owner, "الدفع", true);

        this.order = order;

        setSize(430, 270);
        setLocationRelativeTo(owner);
        setResizable(false);

        JPanel p = new JPanel(new GridLayout(4, 2, 10, 12));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        p.add(new JLabel("الإجمالي:"));

        JLabel total = new JLabel(
                String.format("%.2f د.ل", order.getTotal())
        );

        total.setFont(UIUtils.NORMAL.deriveFont(Font.BOLD, 16f));
        p.add(total);

        p.add(new JLabel("طريقة الدفع:"));
        p.add(cmbMethod);

        p.add(lblInput);
        p.add(txtInput);

        JButton btnConfirm = UIUtils.button("تأكيد الدفع");
        JButton btnCancel = new JButton("إلغاء");

        // تنسيق زر تأكيد الدفع باللون الأحمر
        styleConfirmButton(btnConfirm);

        p.add(btnConfirm);
        p.add(btnCancel);

        add(p);

        cmbMethod.addActionListener(e -> {
            boolean cash =
                    cmbMethod.getSelectedItem() == PaymentMethod.CASH;

            lblInput.setText(
                    cash ? "المبلغ المستلم:" : "رقم البطاقة (16 رقماً):"
            );

            txtInput.setText("");
        });

        btnCancel.addActionListener(e -> dispose());
        btnConfirm.addActionListener(e -> confirm());

        getRootPane().setDefaultButton(btnConfirm);

        UIUtils.applyRTL(getContentPane());
    }

    /**
     * تنسيق زر تأكيد الدفع.
     */
    private void styleConfirmButton(JButton button) {
        button.setBackground(BUTTON_RED);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(BUTTON_DARK_RED);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(BUTTON_RED);
            }
        });
    }

    private void confirm() {
        try {
            Payment payment;

            if (cmbMethod.getSelectedItem() == PaymentMethod.CASH) {
                payment = new CashPayment(
                        order,
                        UIUtils.parseDouble(
                                txtInput.getText(),
                                "المبلغ المستلم"
                        )
                );
            } else {
                payment = new CardPayment(
                        order,
                        txtInput.getText().trim()
                );
            }

            receipt = orderService.checkout(payment);
            dispose();

        } catch (ValidationException | PaymentException ex) {
            UIUtils.error(this, ex.getMessage());

        } catch (DatabaseException ex) {
            UIUtils.error(this, ex.getMessage());
            dispose();
        }
    }

    /** يرجع الإيصال إذا نجح الدفع، وإلا يرجع null. */
    public Receipt getReceipt() {
        return receipt;
    }
}
