package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.exception.CrsException;
import com.crs.model.User;
import com.crs.model.enums.Role;
import com.crs.ui.components.Tables;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Add / update / deactivate Admin & Officer accounts.
 *
 * <p>Talks to {@link com.crs.service.UserService} only — never to the repo or
 * file system.
 */
class UserManagementPanel extends JPanel {

    private final Bootstrap services;
    private final User currentUser;

    private final JTable table = new JTable(Tables.readOnlyModel(
            "User ID", "Name", "Email", "Role", "Active"));

    private final JTextField nameField  = new JTextField(14);
    private final JTextField emailField = new JTextField(20);
    private final JComboBox<Role> roleField = new JComboBox<>(Role.values());
    private final JPasswordField pwField = new JPasswordField(14);

    UserManagementPanel(Bootstrap services, User currentUser) {
        super(new BorderLayout(10, 10));
        this.services    = services;
        this.currentUser = currentUser;
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildForm(),            BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new TitledBorder("Add / update user"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; panel.add(new javax.swing.JLabel("Name"),  c);
        c.gridx = 1;               panel.add(nameField, c);
        c.gridx = 2;               panel.add(new javax.swing.JLabel("Email"), c);
        c.gridx = 3;               panel.add(emailField, c);
        c.gridx = 0; c.gridy = 1; panel.add(new javax.swing.JLabel("Role"), c);
        c.gridx = 1;               panel.add(roleField, c);
        c.gridx = 2;               panel.add(new javax.swing.JLabel("Initial password"), c);
        c.gridx = 3;               panel.add(pwField, c);

        JButton add        = new JButton("Add user");
        JButton deactivate = new JButton("Deactivate selected");
        JButton reactivate = new JButton("Reactivate selected");
        JButton resetPw    = new JButton("Force-reset password");

        c.gridx = 0; c.gridy = 2; panel.add(add, c);
        c.gridx = 1;               panel.add(deactivate, c);
        c.gridx = 2;               panel.add(reactivate, c);
        c.gridx = 3;               panel.add(resetPw, c);

        add.addActionListener(e -> doAdd());
        deactivate.addActionListener(e -> doStatusChange(false));
        reactivate.addActionListener(e -> doStatusChange(true));
        resetPw.addActionListener(e -> doForceReset());

        return panel;
    }

    private void doAdd() {
        try {
            services.userService.addUser(
                    currentUser,
                    (Role) roleField.getSelectedItem(),
                    nameField.getText().trim(),
                    emailField.getText().trim(),
                    new String(pwField.getPassword()));
            services.email.sendAccountConfirmation(emailField.getText().trim(), nameField.getText().trim());
            nameField.setText(""); emailField.setText(""); pwField.setText("");
            refresh();
        } catch (CrsException ex) {
            error(ex);
        }
    }

    private void doStatusChange(boolean activate) {
        String userId = selectedUserId();
        if (userId == null) return;
        try {
            if (activate) services.userService.reactivate(currentUser, userId);
            else          services.userService.deactivate(currentUser, userId);
            refresh();
        } catch (CrsException ex) {
            error(ex);
        }
    }

    private void doForceReset() {
        String userId = selectedUserId();
        if (userId == null) return;
        String pw = JOptionPane.showInputDialog(this,
                "New password (≥ 8 chars):", "Force reset", JOptionPane.PLAIN_MESSAGE);
        if (pw == null) return;
        try {
            services.userService.forceResetPassword(currentUser, userId, pw);
            JOptionPane.showMessageDialog(this, "Password reset.");
        } catch (CrsException ex) {
            error(ex);
        }
    }

    private String selectedUserId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row first.",
                    "No selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (String) table.getValueAt(row, 0);
    }

    private void refresh() {
        Tables.clear(table);
        for (User u : services.userService.listAll()) {
            Tables.addRow(table, u.userId(), u.name(), u.email(),
                    u.role(), u.isActive() ? "Active" : "Inactive");
        }
    }

    private void error(Throwable t) {
        JOptionPane.showMessageDialog(this, t.getMessage(),
                t.getClass().getSimpleName(), JOptionPane.ERROR_MESSAGE);
    }
}
