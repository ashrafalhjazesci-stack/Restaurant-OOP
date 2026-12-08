package com.restaurant.gui;

import com.restaurant.dao.ReportDao;
import com.restaurant.exception.DatabaseException;
import com.restaurant.exception.ValidationException;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** حالة الاستخدام 11: عرض التقارير (الطلبات والمبيعات). */
public class ReportPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final ReportDao reportDao = new ReportDao();
    private final JTextField txtFrom = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtTo = new JTextField(LocalDate.now().toString(), 10);
    private final JLabel lblOrders = new JLabel("عدد الطلبات: 0");
    private final JLabel lblSales = new JLabel("إجمالي المبيعات: 0.00 د.ل");

    private final DefaultTableModel ordersModel =
            UIUtils.readOnlyModel("رقم الطلب", "التاريخ", "الموظف", "طريقة الدفع", "الإجمالي (د.ل)");
    private final DefaultTableModel itemsModel =
            UIUtils.readOnlyModel("الصنف", "التصنيف", "الكمية المباعة", "الإيراد (د.ل)");
    private final DefaultTableModel employeesModel =
            UIUtils.readOnlyModel("الموظف", "عدد الطلبات", "المبيعات (د.ل)");

    public ReportPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEADING, 10, 5));
        filter.add(new JLabel("من تاريخ (yyyy-mm-dd):")); filter.add(txtFrom);
        filter.add(new JLabel("إلى تاريخ:"));             filter.add(txtTo);
        JButton btnShow = UIUtils.button("عرض التقرير");
        filter.add(btnShow);
        lblOrders.setFont(UIUtils.NORMAL.deriveFont(Font.BOLD));
        lblSales.setFont(UIUtils.NORMAL.deriveFont(Font.BOLD));
        filter.add(Box.createHorizontalStrut(25));
        filter.add(lblOrders);
        filter.add(Box.createHorizontalStrut(15));
        filter.add(lblSales);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("الطلبات", new JScrollPane(UIUtils.table(ordersModel)));
        tabs.addTab("الأصناف الأكثر مبيعاً", new JScrollPane(UIUtils.table(itemsModel)));
        tabs.addTab("المبيعات حسب الموظف", new JScrollPane(UIUtils.table(employeesModel)));

        add(filter, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        btnShow.addActionListener(e -> loadReport());
        loadReport();
    }

    private void loadReport() {
        try {
            LocalDate from, to;
            try {
                from = LocalDate.parse(txtFrom.getText().trim());
                to = LocalDate.parse(txtTo.getText().trim());
            } catch (DateTimeParseException ex) {
                throw new ValidationException("يجب كتابة التاريخ بالصيغة yyyy-mm-dd.");
            }
            if (from.isAfter(to)) throw new ValidationException("تاريخ البداية يجب أن يكون قبل تاريخ النهاية.");

            double[] summary = reportDao.getSummary(from, to);
            lblOrders.setText("عدد الطلبات: " + (int) summary[0]);
            lblSales.setText(String.format("إجمالي المبيعات: %.2f د.ل", summary[1]));
            fill(ordersModel, reportDao.getOrders(from, to));
            fill(itemsModel, reportDao.getTopItems(from, to));
            fill(employeesModel, reportDao.getSalesByEmployee(from, to));
        } catch (ValidationException | DatabaseException ex) {
            UIUtils.error(this, ex.getMessage());
        }
    }

    private void fill(DefaultTableModel model, List<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] r : rows) model.addRow(r);
    }
}
