package com.restaurant.gui;

import com.restaurant.exception.DatabaseException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.*;
import com.restaurant.service.EmployeeService;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** حالات الاستخدام 8، 9، 10: إضافة / حذف / تعديل موظف. */
public class EmployeePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final EmployeeService service = new EmployeeService();
    private final User currentUser;
    private final DefaultTableModel model =
            UIUtils.readOnlyModel("الرقم", "الاسم الكامل", "الهاتف", "اسم المستخدم", "الدور");
    private final JTable table = UIUtils.table(model);
    private List<User> users = new ArrayList<>();
    private User selected;

    private final JTextField txtName = new JTextField(14);
    private final JTextField txtPhone = new JTextField(10);
    private final JTextField txtUsername = new JTextField(10);
    private final JPasswordField txtPassword = new JPasswordField(10);
    private final JComboBox<Role> cmbRole = new JComboBox<>(Role.values());

    public EmployeePanel(User currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 5));
        form.setBorder(BorderFactory.createTitledBorder("بيانات الموظف"));
        form.add(new JLabel("الاسم الكامل:"));  form.add(txtName);
        form.add(new JLabel("الهاتف:"));        form.add(txtPhone);
        form.add(new JLabel("اسم المستخدم:"));  form.add(txtUsername);
        form.add(new JLabel("كلمة المرور:"));   form.add(txtPassword);
        form.add(new JLabel("الدور:"));         form.add(cmbRole);
        cmbRole.setSelectedItem(Role.EMPLOYEE);

        JButton btnAdd = UIUtils.button("إضافة موظف");
        JButton btnUpdate = UIUtils.button("تعديل");
        JButton btnRemove = UIUtils.button("حذف");
        JButton btnClear = new JButton("تفريغ الحقول");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEADING));
        buttons.add(btnAdd); buttons.add(btnUpdate); buttons.add(btnRemove); buttons.add(btnClear);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillForm();
        });
        btnAdd.addActionListener(e -> addUser());
        btnUpdate.addActionListener(e -> updateUser());
        btnRemove.addActionListener(e -> removeUser());
        btnClear.addActionListener(e -> clear());
        load();
    }

    private void load() {
        try {
            users = service.getAll();
            model.setRowCount(0);
            for (User u : users)
                model.addRow(new Object[]{u.getId(), u.getFullName(), u.getPhone(), u.getUsername(), u.getRole()});
        } catch (DatabaseException ex) {
            UIUtils.error(this, ex.getMessage());
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selected = users.get(row);
        txtName.setText(selected.getFullName());
        txtPhone.setText(selected.getPhone());
        txtUsername.setText(selected.getUsername());
        txtPassword.setText(selected.getPassword());
        cmbRole.setSelectedItem(selected.getRole());
    }

    /** ينشئ كائن مدير أو موظف حسب الدور المختار. */
    private User buildFromForm(int id) {
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        return cmbRole.getSelectedItem() == Role.ADMIN
                ? new Admin(id, name, phone, username, password, true)
                : new Employee(id, name, phone, username, password, true);
    }

    private void addUser() {
        try {
            service.add(buildFromForm(0));
            UIUtils.info(this, "تمت إضافة الموظف بنجاح.");
            clear();
            load();
        } catch (ValidationException | DatabaseException ex) {
            UIUtils.error(this, ex.getMessage());
        }
    }

    private void updateUser() {
        try {
            if (selected == null) throw new ValidationException("اختر موظفاً من الجدول لتعديله.");
            if (selected.getId() == currentUser.getId() && cmbRole.getSelectedItem() != Role.ADMIN)
                throw new ValidationException("لا يمكنك إزالة صلاحية المدير عن حسابك.");
            service.update(buildFromForm(selected.getId()));
            UIUtils.info(this, "تم تعديل بيانات الموظف بنجاح.");
            clear();
            load();
        } catch (ValidationException | DatabaseException ex) {
            UIUtils.error(this, ex.getMessage());
        }
    }

    private void removeUser() {
        try {
            if (selected == null) throw new ValidationException("اختر موظفاً من الجدول لحذفه.");
            if (!UIUtils.confirm(this, "هل تريد حذف الموظف \"" + selected.getFullName() + "\"؟")) return;
            service.remove(selected, currentUser);
            clear();
            load();
        } catch (ValidationException | DatabaseException ex) {
            UIUtils.error(this, ex.getMessage());
        }
    }

    private void clear() {
        selected = null;
        table.clearSelection();
        txtName.setText("");
        txtPhone.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        cmbRole.setSelectedItem(Role.EMPLOYEE);
    }
}
