
package com.restaurant.gui;

import com.restaurant.model.Printable;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.print.PrinterException;

/** حالة الاستخدام 6: عرض الإيصال وطباعته. */
public class ReceiptDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private static final Color BUTTON_RED = new Color(178, 34, 34);
    private static final Color BUTTON_DARK_RED = new Color(145, 25, 25);

    public ReceiptDialog(Frame owner, Printable document) {
        super(owner, "الإيصال", true);

        setSize(440, 520);
        setLocationRelativeTo(owner);

        JTextArea area = new JTextArea(document.print());

        area.setFont(UIUtils.NORMAL.deriveFont(15f));
        area.setEditable(false);
        area.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        JButton btnPrint = UIUtils.button("طباعة");
        JButton btnClose = new JButton("إغلاق");

        // تنسيق زر الطباعة باللون الأحمر
        stylePrintButton(btnPrint);

        JPanel buttons = new JPanel();
        buttons.add(btnPrint);
        buttons.add(btnClose);

        add(new JScrollPane(area), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        btnPrint.addActionListener(e -> {
            try {
                area.print();

            } catch (PrinterException ex) {
                UIUtils.error(
                        this,
                        "فشلت الطباعة: " + ex.getMessage()
                );
            }
        });

        btnClose.addActionListener(e -> dispose());

        UIUtils.applyRTL(getContentPane());
    }

    /**
     * تنسيق زر الطباعة.
     */
    private void stylePrintButton(JButton button) {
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
}
