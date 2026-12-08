package com.restaurant.gui;

import com.restaurant.model.Printable;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.print.PrinterException;

/** حالة الاستخدام 6: عرض الإيصال وطباعته. */
public class ReceiptDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    public ReceiptDialog(Frame owner, Printable document) {
        super(owner, "الإيصال", true);
        setSize(440, 520);
        setLocationRelativeTo(owner);

        JTextArea area = new JTextArea(document.print());
        area.setFont(UIUtils.NORMAL.deriveFont(15f));
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnPrint = UIUtils.button("طباعة");
        JButton btnClose = new JButton("إغلاق");
        JPanel buttons = new JPanel();
        buttons.add(btnPrint);
        buttons.add(btnClose);
        add(new JScrollPane(area), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        btnPrint.addActionListener(e -> {
            try {
                area.print();
            } catch (PrinterException ex) {
                UIUtils.error(this, "فشلت الطباعة: " + ex.getMessage());
            }
        });
        btnClose.addActionListener(e -> dispose());
        UIUtils.applyRTL(getContentPane());
    }
}
