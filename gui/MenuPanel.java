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
import java.util.ArrayList;
import java.util.List;

/** حالة الاستخدام 7: إدارة الأصناف (إضافة / تعديل / حذف). */
public class MenuPanel extends JPanel {
    private final MenuService service = new MenuService();
    private final DefaultTableModel model =
            UIUtils.readOnlyModel("الرقم", "الاسم", "التصنيف", "الحجم", "السعر (د.ل)", "متوفر");
    private final JTable table = UIUtils.table(model);
    private List<MenuItem> items = new ArrayList<>();

    private final JTextField txtName = new JTextField(15);
    private final JTextField txtPrice = new JTextField(8);
    private final JComboBox<ItemCategory> cmbCategory = new JComboBox<>(ItemCategory.values());
    private final JComboBox<PortionSize> cmbPortion = new JComboBox<>(PortionSize.values());
    private final JCheckBox chkAvailable = new JCheckBox("متوفر", true);
    private MenuItem selected;

    public MenuPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 5));
        form.setBorder(BorderFactory.createTitledBorder("بيانات الصنف"));
        form.add(new JLabel("الاسم:"));    form.add(txtName);
        form.add(new JLabel("التصنيف:"));  form.add(cmbCategory);
        form.add(new JLabel("الحجم:"));    form.add(cmbPortion);
        form.add(new JLabel("السعر:"));    form.add(txtPrice);
        form.add(chkAvailable);

        JButton btnAdd = UIUtils.button("إضافة");
        JButton btnUpdate = UIUtils.button("تعديل");
        JButton btnDelete = UIUtils.button("حذف");
        JButton btnClear = new JButton("تفريغ الحقول");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEADING));
        buttons.add(btnAdd); buttons.add(btnUpdate); buttons.add(btnDelete); buttons.add(btnClear);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        cmbCategory.addActionListener(e ->
                cmbPortion.setEnabled(cmbCategory.getSelectedItem() == ItemCategory.MEAL));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillForm();
        });
        btnAdd.addActionListener(e -> save(false));
        btnUpdate.addActionListener(e -> save(true));
        btnDelete.addActionListener(e -> remove());
        btnClear.addActionListener(e -> clear());
        load();
    }

    private void load() {
        try {
            items = service.getAll();
            model.setRowCount(0);
            for (MenuItem m : items) {
                String portion = (m instanceof Meal meal) ? meal.getPortion().getLabel() : "-";
                model.addRow(new Object[]{m.getId(), m.getName(), m.getCategory(), portion,
                        String.format("%.2f", m.getPrice()), m.isAvailable() ? "نعم" : "لا"});
            }
        } catch (DatabaseException ex) {
            UIUtils.error(this, ex.getMessage());
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selected = items.get(row);
        txtName.setText(selected.getName());
        txtPrice.setText(String.valueOf(selected.getPrice()));
        cmbCategory.setSelectedItem(selected.getCategory());
        chkAvailable.setSelected(selected.isAvailable());
        if (selected instanceof Meal meal) cmbPortion.setSelectedItem(meal.getPortion());
    }

    /** ينشئ وجبة أو مشروباً حسب التصنيف المختار. */
    private MenuItem buildFromForm(int id) throws ValidationException {
        double price = UIUtils.parseDouble(txtPrice.getText(), "السعر");
        String name = txtName.getText().trim();
        if (cmbCategory.getSelectedItem() == ItemCategory.MEAL)
            return new Meal(id, name, price, chkAvailable.isSelected(), (PortionSize) cmbPortion.getSelectedItem());
        return new Drink(id, name, price, chkAvailable.isSelected());
    }

    private void save(boolean isUpdate) {
        try {
            if (isUpdate && selected == null) throw new ValidationException("اختر صنفاً من الجدول لتعديله.");
            service.save(buildFromForm(isUpdate ? selected.getId() : 0));
            UIUtils.info(this, isUpdate ? "تم تعديل الصنف بنجاح." : "تمت إضافة الصنف بنجاح.");
            clear();
            load();
        } catch (ValidationException | DatabaseException ex) {
            UIUtils.error(this, ex.getMessage());
        }
    }

    private void remove() {
        if (selected == null) { UIUtils.error(this, "اختر صنفاً من الجدول لحذفه."); return; }
        if (!UIUtils.confirm(this, "هل تريد حذف \"" + selected.getName() + "\"؟")) return;
        try {
            service.remove(selected.getId());
            clear();
            load();
        } catch (DatabaseException ex) {
            UIUtils.error(this, ex.getMessage());
        }
    }

    private void clear() {
        selected = null;
        table.clearSelection();
        txtName.setText("");
        txtPrice.setText("");
        cmbCategory.setSelectedIndex(0);
        chkAvailable.setSelected(true);
    }
}
