
package com.restaurant.gui;

import com.restaurant.exception.DatabaseException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.*;
import com.restaurant.service.EmployeeService;
import com.restaurant.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** حالات الاستخدام 8، 9، 10: إضافة / حذف / تعديل موظف. */
public class EmployeePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final EmployeeService service = new EmployeeService();
    private final User currentUser;

    private final DefaultTableModel model =
            UIUtils.readOnlyModel(
                    "الرقم",
                    "الاسم الكامل",
                    "الهاتف",
                    "اسم المستخدم",
                    "الدور"
            );

    private final JTable table = UIUtils.table(model);

    private List<User> users = new ArrayList<>();
    private User selected;

    private final JTextField txtName = new JTextField(14);
    private final JTextField txtPhone = new JTextField(10);
    private final JTextField txtUsername = new JTextField(10);
    private final JPasswordField txtPassword = new JPasswordField(10);
    private final JComboBox<Role> cmbRole = new JComboBox<>(Role.values());

    // لون الأزرار الرصاصي الغامق
    private static final Color DARK_GRAY = new Color(52, 58, 64);

    // لون عناوين الجدول الأحمر
    private static final Color RED = new Color(185, 28, 28);

    public EmployeePanel(User currentUser) {

        this.currentUser = currentUser;

        setFont(new Font("Tahoma", Font.PLAIN, 14));
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(248, 249, 250));

        // لوحة بيانات الموظف
        JPanel form = new JPanel(
                new FlowLayout(FlowLayout.LEADING, 12, 10)
        );

        form.setBackground(Color.WHITE);

        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(
                                new Color(200, 200, 200), 1
                        ),
                        " بيانات الموظف ",
                        javax.swing.border.TitledBorder.RIGHT,
                        javax.swing.border.TitledBorder.TOP,
                        new Font("Tahoma", Font.BOLD, 12),
                        Color.BLACK
                ),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // تنسيق الحقول
        styleComponent(txtName);
        styleComponent(txtPhone);
        styleComponent(txtUsername);
        styleComponent(txtPassword);
        styleComponent(cmbRole);

        form.add(createLabel("الاسم الكامل:"));
        form.add(txtName);

        form.add(createLabel("الهاتف:"));
        form.add(txtPhone);

        form.add(createLabel("اسم المستخدم:"));
        form.add(txtUsername);

        form.add(createLabel("كلمة المرور:"));
        form.add(txtPassword);

        form.add(createLabel("الدور:"));
        form.add(cmbRole);

        cmbRole.setSelectedItem(Role.EMPLOYEE);

        // الأزرار
        JButton btnAdd = createStyledButton("إضافة موظف");
        JButton btnUpdate = createStyledButton("تعديل");
        JButton btnRemove = createStyledButton("حذف");
        JButton btnClear = createStyledButton("تفريغ الحقول");

        // لوحة الأزرار
        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEADING, 10, 5)
        );

        buttons.setOpaque(false);

        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnRemove);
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

        // أحداث اختيار الموظف
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });

        // أحداث الأزرار
        btnAdd.addActionListener(e -> addUser());
        btnUpdate.addActionListener(e -> updateUser());
        btnRemove.addActionListener(e -> removeUser());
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
    private JButton createStyledButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Tahoma", Font.BOLD, 13));

        // لون النص أبيض
        button.setForeground(Color.WHITE);

        // لون الخلفية رصاصي غامق
        button.setBackground(DARK_GRAY);

        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setOpaque(true);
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

                        button.setBackground(Color.BLACK);
                    }

                    @Override
                    public void mouseExited(
                            java.awt.event.MouseEvent evt) {

                        button.setBackground(DARK_GRAY);
                    }
                }
        );

        return button;
    }

    // تنسيق الجدول وعناوين الأعمدة
    private void styleTable() {

        JTableHeader header = table.getTableHeader();

        // ارتفاع عناوين الأعمدة
        header.setPreferredSize(
                new Dimension(
                        header.getPreferredSize().width, 34
                )
        );

        header.setBackground(RED);
        header.setReorderingAllowed(false);

        // تنسيق نص عناوين الأعمدة
        DefaultTableCellRenderer headerRenderer =
                new DefaultTableCellRenderer();

        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        headerRenderer.setVerticalAlignment(JLabel.CENTER);

        // خلفية العناوين حمراء
        headerRenderer.setBackground(RED);

        // النص أبيض
        headerRenderer.setForeground(Color.WHITE);

        headerRenderer.setFont(
                new Font("Tahoma", Font.BOLD, 14)
        );

        // تطبيق التنسيق على جميع الأعمدة
        for (int i = 0; i < table.getColumnCount(); i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setHeaderRenderer(headerRenderer);
        }

        // تنسيق الصفوف
        table.setRowHeight(28);
        table.setFont(new Font("Tahoma", Font.PLAIN, 13));

        // خلفية الجدول بيضاء
        table.setBackground(Color.WHITE);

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

            users = service.getAll();

            model.setRowCount(0);

            for (User u : users) {

                model.addRow(new Object[]{

                        String.format(Locale.ROOT, "%d", u.getId()),
                        u.getFullName(),
                        u.getPhone(),
                        u.getUsername(),
                        u.getRole()

                });
            }

        } catch (DatabaseException ex) {

            UIUtils.error(this, ex.getMessage());
        }
    }

    // تعبئة الحقول عند اختيار موظف من الجدول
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

    // إضافة موظف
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

    // تعديل بيانات موظف
    private void updateUser() {

        try {

            if (selected == null)
                throw new ValidationException(
                        "اختر موظفاً من الجدول لتعديله."
                );

            if (selected.getId() == currentUser.getId()
                    && cmbRole.getSelectedItem() != Role.ADMIN)

                throw new ValidationException(
                        "لا يمكنك إزالة صلاحية المدير عن حسابك."
                );

            service.update(buildFromForm(selected.getId()));

            UIUtils.info(this, "تم تعديل بيانات الموظف بنجاح.");

            clear();
            load();

        } catch (ValidationException | DatabaseException ex) {

            UIUtils.error(this, ex.getMessage());
        }
    }

    // حذف موظف
    private void removeUser() {

        try {

            if (selected == null)
                throw new ValidationException(
                        "اختر موظفاً من الجدول لحذفه."
                );

            if (!UIUtils.confirm(
                    this,
                    "هل تريد حذف الموظف \"" +
                            selected.getFullName() + "\"؟"
            )) return;

            service.remove(selected, currentUser);

            clear();
            load();

        } catch (ValidationException | DatabaseException ex) {

            UIUtils.error(this, ex.getMessage());
        }
    }

    // تفريغ الحقول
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
