package com.restaurant.util;

import com.restaurant.exception.ValidationException;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Collections;

/** أدوات مشتركة لتنسيق جميع الشاشات باللغة العربية ومن اليمين لليسار. */
public final class UIUtils {
    public static final Color PRIMARY = new Color(170, 45, 35);
    public static final Color LIGHT = new Color(250, 240, 230);
    public static final ComponentOrientation RTL = ComponentOrientation.RIGHT_TO_LEFT;
    public static final String FONT_NAME = "Tahoma";
    public static final Font TITLE = new Font(FONT_NAME, Font.BOLD, 22);
    public static final Font NORMAL = new Font(FONT_NAME, Font.PLAIN, 14);

    private UIUtils() { }

    /** تهيئة الخط العربي ونصوص أزرار الرسائل. تُستدعى مرة واحدة عند بدء البرنامج. */
    public static void setupArabicUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // سيتم استخدام الشكل الافتراضي
        }
        FontUIResource font = new FontUIResource(FONT_NAME, Font.PLAIN, 14);
        for (Object key : Collections.list(UIManager.getDefaults().keys())) {
            if (UIManager.get(key) instanceof FontUIResource) UIManager.put(key, font);
        }
        UIManager.put("OptionPane.yesButtonText", "نعم");
        UIManager.put("OptionPane.noButtonText", "لا");
        UIManager.put("OptionPane.okButtonText", "موافق");
        UIManager.put("OptionPane.cancelButtonText", "إلغاء");
    }

    /** يجعل النافذة أو اللوحة بالكامل من اليمين لليسار. */
    public static void applyRTL(Component c) {
        c.applyComponentOrientation(RTL);
    }

    public static JButton button(String text) {
        JButton b = new JButton(text);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(NORMAL.deriveFont(Font.BOLD));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(TITLE);
        l.setForeground(PRIMARY);
        return l;
    }

    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(28);
        t.setFont(NORMAL);
        t.getTableHeader().setFont(NORMAL.deriveFont(Font.BOLD));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return t;
    }

    private static JOptionPane rtlPane(String msg, int type, int options) {
        JOptionPane pane = new JOptionPane(msg, type, options);
        pane.applyComponentOrientation(RTL);
        return pane;
    }

    public static void error(Component parent, String msg) {
        rtlPane(msg, JOptionPane.ERROR_MESSAGE, JOptionPane.DEFAULT_OPTION)
                .createDialog(parent, "خطأ").setVisible(true);
    }

    public static void info(Component parent, String msg) {
        rtlPane(msg, JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION)
                .createDialog(parent, "معلومة").setVisible(true);
    }

    public static boolean confirm(Component parent, String msg) {
        JOptionPane pane = rtlPane(msg, JOptionPane.QUESTION_MESSAGE, JOptionPane.YES_NO_OPTION);
        pane.createDialog(parent, "تأكيد").setVisible(true);
        Object value = pane.getValue();
        return value instanceof Integer i && i == JOptionPane.YES_OPTION;
    }

    public static double parseDouble(String text, String field) throws ValidationException {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("حقل \"" + field + "\" يجب أن يكون رقماً صحيحاً.");
        }
    }
}
