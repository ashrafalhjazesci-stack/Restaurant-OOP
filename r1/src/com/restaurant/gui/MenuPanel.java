
package com.restaurant.gui;

import com.restaurant.exception.DatabaseException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.*;
import com.restaurant.model.MenuItem;
import com.restaurant.service.MenuService;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import java.util.Locale;

/** حالة الاستخدام 7: إدارة الأصناف (إضافة / تعديل / حذف). */
public class MenuPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final MenuService service = new MenuService();

    private final DefaultTableModel model =
            UIUtils.readOnlyModel(
                    "الرقم",
                    "الاسم",
                    "التصنيف",
                    "الحجم",
                    "السعر (د.ل)",
                    "متوفر"
            );

    private final JTable table = UIUtils.table(model);

    private List<MenuItem> items = new ArrayList<>();

    private final JTextField txtName = new JTextField(15);
    private final JTextField txtPrice = new JTextField(8);

    private final JComboBox<ItemCategory> cmbCategory =
            new JComboBox<>(ItemCategory.values());

    private final JComboBox<PortionSize> cmbPortion =
            new JComboBox<>(PortionSize.values());

    private final JCheckBox chkAvailable =
            new JCheckBox("متوفر", true);

    private MenuItem selected;

    // الألوان الرئيسية للتصميم
    private static final Color NAVY_BLUE =
            new Color(255, 255, 255);

    private static final Color RED =
            new Color(185, 28, 28);

    public MenuPanel() {

        setFont(new Font("Tahoma", Font.PLAIN, 14));
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(248, 249, 250));

        // لوحة النموذج
        JPanel form = new JPanel(
                new FlowLayout(FlowLayout.LEADING, 12, 10)
        );

        form.setBackground(Color.WHITE);

        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(
                                new Color(200, 200, 200), 1
                        ),
                        " بيانات الصنف ",
                        javax.swing.border.TitledBorder.RIGHT,
                        javax.swing.border.TitledBorder.TOP,
                        new Font("Tahoma", Font.BOLD, 12),
                        new Color(0,0,0)
                ),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // تنسيق الحقول
        styleComponent(txtName);
        styleComponent(txtPrice);
        styleComponent(cmbCategory);
        styleComponent(cmbPortion);

        chkAvailable.setBackground(Color.WHITE);
        chkAvailable.setFont(new Font("Tahoma", Font.PLAIN, 13));

        form.add(createLabel("الاسم:"));
        form.add(txtName);
        
        form.add(createLabel("التصنيف:"));
        form.add(cmbCategory);

        form.add(createLabel("الحجم:"));
        form.add(cmbPortion);

        form.add(createLabel("السعر:"));
        form.add(txtPrice);

        form.add(chkAvailable);

        // الأزرار
        JButton btnAdd =
                createStyledButton("إضافة", NAVY_BLUE);

        JButton btnUpdate =
                createStyledButton("تعديل", NAVY_BLUE);

        JButton btnDelete =
                createStyledButton("حذف", RED);

        JButton btnClear =
                createStyledButton("تفريغ الحقول", NAVY_BLUE);

        // لوحة الأزرار
        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEADING, 10, 5)
        );

        buttons.setOpaque(false);

        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        // اللوحة العلوية
        JPanel top = new JPanel(
                new BorderLayout(0, 10)
        );

        top.setOpaque(false);

        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        // تنسيق الجدول
        styleTable();

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 220, 220)
                )
        );

        add(scrollPane, BorderLayout.CENTER);

        // أحداث الاختيار
        cmbCategory.addActionListener(e ->
                cmbPortion.setEnabled(
                        cmbCategory.getSelectedItem() == ItemCategory.MEAL
                )
        );

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });

        // أحداث الأزرار
        btnAdd.addActionListener(e -> save(false));
        btnUpdate.addActionListener(e -> save(true));
        btnDelete.addActionListener(e -> remove());
        btnClear.addActionListener(e -> clear());

        // تحميل البيانات
        load();
    }

    // إنشاء العناوين
    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Tahoma", Font.BOLD, 13));
        label.setForeground(new Color(55, 65, 81));

        return label;
    }

    // تنسيق الحقول
    private void styleComponent(JComponent c) {

        c.setPreferredSize(
                new Dimension(
                        c.getPreferredSize().width, 30
                )
        );

        c.setFont(new Font("Tahoma", Font.PLAIN, 13));
    }

    // إنشاء الأزرار وتنسيقها
    private JButton createStyledButton(String text, Color bgColor) {

        JButton button = new JButton(text);

        button.setFont(new Font("Tahoma", Font.BOLD, 13));

        // لون النص أبيض
        button.setForeground(Color.WHITE);

        // لون الخلفية
        button.setBackground(new Color(52, 58, 64));
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        
        button.setOpaque(true);
        button.setContentAreaFilled(true);

        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        // تأثير عند مرور مؤشر الماوس
        button.addMouseListener(
                new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(
                    java.awt.event.MouseEvent evt) {

                button.setBackground(new Color(0,0,0));
            }

            @Override
            public void mouseExited(
                    java.awt.event.MouseEvent evt) {

                button.setBackground(new Color(52, 58, 64));
            }
        });

        return button;
    }

    // تنسيق الجدول وعناوين الأعمدة
    private void styleTable() {
    	// الحصول على عناوين الأعمدة
    	JTableHeader header = table.getTableHeader();

    	// التحكم في ارتفاع عناوين الأعمدة
    	header.setPreferredSize(new Dimension(
    	        header.getPreferredSize().width, 34
    	));

    	// لون خلفية العناوين
    	header.setBackground(new Color(52, 58, 64)); // رصاصي غامق

    	// منع تحريك الأعمدة
    	header.setReorderingAllowed(false);

    	// تنسيق نص عناوين الأعمدة
    	DefaultTableCellRenderer headerRenderer =
    	        new DefaultTableCellRenderer();

    	headerRenderer.setHorizontalAlignment(JLabel.CENTER);
    	headerRenderer.setVerticalAlignment(JLabel.CENTER);

    	// لون خلفية العناوين
    	headerRenderer.setBackground(new Color(185, 28, 28));

    	// لون النص
    	headerRenderer.setForeground(Color.WHITE);

    	// نوع وحجم الخط
    	headerRenderer.setFont(
    	        new Font("Tahoma", Font.BOLD, 14)
    	);

    	// تطبيق التنسيق على جميع الأعمدة
    	for (int i = 0; i < table.getColumnCount(); i++) {

    	    table.getColumnModel()
    	            .getColumn(i)
    	            .setHeaderRenderer(headerRenderer);
    	}
    	
    	
    	
    	
    	

        table.setRowHeight(28);
        table.setFont(new Font("Tahoma", Font.PLAIN, 13));

        // خلفية الجدول بيضاء
        table.setBackground(Color.WHITE);

        // تنسيق الصفوف
        table.setSelectionBackground(
                new Color(219, 234, 254)
        );

        table.setSelectionForeground(Color.BLACK);

        table.setGridColor(
                new Color(229, 231, 235)
        );

        // توسيط محتويات الخلايا
        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }
    }

    // تحميل البيانات من قاعدة البيانات
    private void load() {

        try {

            items = service.getAll();

            model.setRowCount(0);

            for (MenuItem m : items) {

                String portion =
                        (m instanceof Meal meal)
                                ? meal.getPortion().getLabel()
                                : "-";

                model.addRow(new Object[]{

                		String.format(Locale.ROOT, "%d", m.getId()),
                        m.getName(),
                        m.getCategory(),
                        portion,
                        String.format(Locale.ROOT, "%.2f", m.getPrice()),
                        m.isAvailable() ? "نعم" : "لا"

                });
            }

        } catch (DatabaseException ex) {

            UIUtils.error(this, ex.getMessage());
        }
    }

    // تعبئة الحقول عند اختيار صنف من الجدول
    private void fillForm() {

        int row = table.getSelectedRow();

        if (row < 0) return;

        selected = items.get(row);

        txtName.setText(selected.getName());

        txtPrice.setText(
                String.valueOf(selected.getPrice())
        );

        cmbCategory.setSelectedItem(
                selected.getCategory()
        );

        chkAvailable.setSelected(
                selected.isAvailable()
        );

        if (selected instanceof Meal meal) {

            cmbPortion.setSelectedItem(
                    meal.getPortion()
            );
        }
    }

    // إنشاء الصنف من بيانات الحقول
    private MenuItem buildFromForm(int id)
            throws ValidationException {

        double price = UIUtils.parseDouble(
                txtPrice.getText(), "السعر"
        );

        String name = txtName.getText().trim();

        if (cmbCategory.getSelectedItem() == ItemCategory.MEAL) {

            return new Meal(
                    id,
                    name,
                    price,
                    chkAvailable.isSelected(),
                    (PortionSize) cmbPortion.getSelectedItem()
            );
        }

        return new Drink(
                id,
                name,
                price,
                chkAvailable.isSelected()
        );
    }

    // إضافة أو تعديل صنف
    private void save(boolean isUpdate) {

        try {

            if (isUpdate && selected == null) {

                throw new ValidationException(
                        "اختر صنفاً من الجدول لتعديله."
                );
            }

            service.save(
                    buildFromForm(
                            isUpdate ? selected.getId() : 0
                    )
            );

            UIUtils.info(
                    this,
                    isUpdate
                            ? "تم تعديل الصنف بنجاح."
                            : "تمت إضافة الصنف بنجاح."
            );

            clear();
            load();

        } catch (ValidationException | DatabaseException ex) {

            UIUtils.error(this, ex.getMessage());
        }
    }

    // حذف صنف
    private void remove() {

        if (selected == null) {

            UIUtils.error(
                    this,
                    "اختر صنفاً من الجدول لحذفه."
            );

            return;
        }

        if (!UIUtils.confirm(
                this,
                "هل تريد حذف \"" + selected.getName() + "\"؟"
        )) {
            return;
        }

        try {

            service.remove(selected.getId());

            clear();
            load();

        } catch (DatabaseException ex) {

            UIUtils.error(this, ex.getMessage());
        }
    }

    // تفريغ الحقول
    private void clear() {

        selected = null;

        table.clearSelection();

        txtName.setText("");
        txtPrice.setText("");

        cmbCategory.setSelectedIndex(0);

        chkAvailable.setSelected(true);
    }
}
