
package com.restaurant.gui;

import com.restaurant.dao.ReportDao;
import com.restaurant.exception.DatabaseException;
import com.restaurant.exception.ValidationException;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

 /** حالة الاستخدام 11: عرض التقارير (الطلبات والمبيعات). */
public class ReportPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color DARK_GRAY = new Color(52, 58, 64);
    private static final Color RED = new Color(185, 28, 28);
    private static final Color LIGHT_BACKGROUND = new Color(248, 249, 250);
    private static final Color GRID_COLOR = new Color(229, 231, 235);
    private static final Color SELECTED_COLOR = new Color(219, 234, 254);

    private final ReportDao reportDao = new ReportDao();

    private final JTextField txtFrom =
            new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);

    private final JTextField txtTo =
            new JTextField(LocalDate.now().toString(), 10);

    private final JLabel lblOrders = new JLabel("عدد الطلبات: 0");
    private final JLabel lblSales = new JLabel("إجمالي المبيعات: 0.00 د.ل");

    private final DefaultTableModel ordersModel =
            UIUtils.readOnlyModel("رقم الطلب", "التاريخ", "الموظف",
                    "طريقة الدفع", "الإجمالي (د.ل)");

    private final DefaultTableModel itemsModel =
            UIUtils.readOnlyModel("الصنف", "التصنيف",
                    "الكمية المباعة", "الإيراد (د.ل)");

    private final DefaultTableModel employeesModel =
            UIUtils.readOnlyModel("الموظف", "عدد الطلبات", "المبيعات (د.ل)");

    private final JTable ordersTable = UIUtils.table(ordersModel);
    private final JTable itemsTable = UIUtils.table(itemsModel);
    private final JTable employeesTable = UIUtils.table(employeesModel);

    public ReportPanel() {

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(LIGHT_BACKGROUND);
        setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        // تنسيق حقول التاريخ
        styleComponent(txtFrom);
        styleComponent(txtTo);

        // لوحة الفلترة
        JPanel filter = new JPanel(
                new FlowLayout(FlowLayout.LEADING, 12, 10));

        filter.setBackground(Color.WHITE);
        filter.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(GRID_COLOR),
                "تحديد فترة التقرير",
                TitledBorder.RIGHT,
                TitledBorder.TOP,
                new Font("Tahoma", Font.BOLD, 12),
                DARK_GRAY
        ));

        filter.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JLabel lblFrom = new JLabel("من تاريخ (yyyy-mm-dd):");
        JLabel lblTo = new JLabel("إلى تاريخ:");

        styleLabel(lblFrom);
        styleLabel(lblTo);

        filter.add(lblFrom);
        filter.add(txtFrom);
        filter.add(lblTo);
        filter.add(txtTo);

        JButton btnShow = createStyledButton("عرض التقرير");
        filter.add(btnShow);

        // تنسيق ملخص التقارير
        styleSummaryLabel(lblOrders);
        styleSummaryLabel(lblSales);

        filter.add(Box.createHorizontalStrut(15));
        filter.add(lblOrders);
        filter.add(Box.createHorizontalStrut(10));
        filter.add(lblSales);

        // الجداول
        styleTable(ordersTable);
        styleTable(itemsTable);
        styleTable(employeesTable);

        // التبويبات
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Tahoma", Font.BOLD, 13));
        tabs.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        tabs.addTab("الطلبات", new JScrollPane(ordersTable));
        tabs.addTab("الأصناف الأكثر مبيعاً", new JScrollPane(itemsTable));
        tabs.addTab("المبيعات حسب الموظف", new JScrollPane(employeesTable));

        tabs.setBackground(Color.WHITE);

        add(filter, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        btnShow.addActionListener(e -> loadReport());

        loadReport();
    }

    // تنسيق الحقول
    private void styleComponent(JTextField field) {
        field.setFont(new Font("Tahoma", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(
                field.getPreferredSize().width, 30));
        field.setBackground(Color.WHITE);
        field.setForeground(Color.BLACK);
        field.setHorizontalAlignment(JTextField.CENTER);
    }

    // تنسيق العناوين
    private void styleLabel(JLabel label) {
        label.setFont(new Font("Tahoma", Font.PLAIN, 12));
        label.setForeground(DARK_GRAY);
    }

    // تنسيق ملخص الطلبات والمبيعات
    private void styleSummaryLabel(JLabel label) {
        label.setFont(new Font("Tahoma", Font.BOLD, 13));
        label.setForeground(DARK_GRAY);
    }

    // تنسيق الأزرار
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);

        button.setFont(new Font("Tahoma", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(DARK_GRAY);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(125, 32));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(Color.BLACK);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(DARK_GRAY);
            }
        });

        return button;
    }

    // تنسيق الجداول
    private void styleTable(JTable table) {

        table.setRowHeight(28);
        table.setFont(new Font("Tahoma", Font.PLAIN, 13));
        table.setBackground(Color.WHITE);
        table.setForeground(Color.BLACK);
        table.setSelectionBackground(SELECTED_COLOR);
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(GRID_COLOR);
        table.setShowGrid(true);
        table.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(
                header.getPreferredSize().width, 34));
        header.setBackground(RED);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Tahoma", Font.BOLD, 14));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer =
                new DefaultTableCellRenderer();

        headerRenderer.setBackground(RED);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(new Font("Tahoma", Font.BOLD, 14));
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        headerRenderer.setOpaque(true);

        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i)
                    .setHeaderRenderer(headerRenderer);
        }

        DefaultTableCellRenderer cellRenderer =
                new DefaultTableCellRenderer();

        cellRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        cellRenderer.setFont(new Font("Tahoma", Font.PLAIN, 13));

        table.setDefaultRenderer(Object.class, cellRenderer);
    }

    private void loadReport() {
        try {
            LocalDate from, to;

            try {
                from = LocalDate.parse(txtFrom.getText().trim());
                to = LocalDate.parse(txtTo.getText().trim());
            } catch (DateTimeParseException ex) {
                throw new ValidationException(
                        "يجب كتابة التاريخ بالصيغة yyyy-mm-dd.");
            }

            if (from.isAfter(to)) {
                throw new ValidationException(
                        "تاريخ البداية يجب أن يكون قبل تاريخ النهاية.");
            }

            double[] summary = reportDao.getSummary(from, to);

            lblOrders.setText(String.format(
                    Locale.ROOT, "عدد الطلبات: %d", (int) summary[0]));

            lblSales.setText(String.format(
                    Locale.ROOT, "إجمالي المبيعات: %.2f د.ل", summary[1]));

            fill(ordersModel, reportDao.getOrders(from, to));
            fill(itemsModel, reportDao.getTopItems(from, to));
            fill(employeesModel, reportDao.getSalesByEmployee(from, to));

        } catch (ValidationException | DatabaseException ex) {
            UIUtils.error(this, ex.getMessage());
        }
    }

    private void fill(DefaultTableModel model, List<Object[]> rows) {
        model.setRowCount(0);

        for (Object[] r : rows) {
            Object[] formattedRow = r.clone();

            // عرض الأرقام بصيغة إنجليزية
            for (int i = 0; i < formattedRow.length; i++) {
                if (formattedRow[i] instanceof Integer) {
                    formattedRow[i] = String.format(
                            Locale.ROOT, "%d", (Integer) formattedRow[i]);
                } else if (formattedRow[i] instanceof Double) {
                    formattedRow[i] = String.format(
                            Locale.ROOT, "%.2f", (Double) formattedRow[i]);
                }
            }

            model.addRow(formattedRow);
        }
    }
}
