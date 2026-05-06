package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.exception.CrsException;
import com.crs.model.Student;
import com.crs.model.User;
import com.crs.ui.components.Tables;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Manage student records (Admin only). */
class StudentManagementPanel extends JPanel {

    private final Bootstrap services;
    private final User currentUser;

    private final JTable table = new JTable(Tables.readOnlyModel(
            "Student ID", "First name", "Last name", "Programme", "Year", "Email"));

    private final JTextField firstField    = new JTextField(10);
    private final JTextField lastField     = new JTextField(10);
    private final JTextField programField  = new JTextField(14);
    private final JTextField yearField     = new JTextField(3);
    private final JTextField emailField    = new JTextField(20);

    StudentManagementPanel(Bootstrap services, User currentUser) {
        super(new BorderLayout(10, 10));
        this.services    = services;
        this.currentUser = currentUser;
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Add / update student"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; p.add(new javax.swing.JLabel("First name"), c);
        c.gridx = 1;               p.add(firstField, c);
        c.gridx = 2;               p.add(new javax.swing.JLabel("Last name"), c);
        c.gridx = 3;               p.add(lastField, c);
        c.gridx = 0; c.gridy = 1; p.add(new javax.swing.JLabel("Programme"), c);
        c.gridx = 1;               p.add(programField, c);
        c.gridx = 2;               p.add(new javax.swing.JLabel("Year"), c);
        c.gridx = 3;               p.add(yearField, c);
        c.gridx = 0; c.gridy = 2; p.add(new javax.swing.JLabel("Email"), c);
        c.gridx = 1;               p.add(emailField, c);

        JButton add = new JButton("Add student");
        JButton update = new JButton("Update selected");
        c.gridx = 2; c.gridy = 2; p.add(add, c);
        c.gridx = 3;               p.add(update, c);

        add.addActionListener(e -> doAdd());
        update.addActionListener(e -> doUpdate());

        // Pre-fill the form when a row is selected
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            firstField.setText((String) table.getValueAt(row, 1));
            lastField.setText((String) table.getValueAt(row, 2));
            programField.setText((String) table.getValueAt(row, 3));
            yearField.setText(String.valueOf(table.getValueAt(row, 4)));
            emailField.setText((String) table.getValueAt(row, 5));
        });

        return p;
    }

    private void doAdd() {
        try {
            int year = Integer.parseInt(yearField.getText().trim());
            services.studentService.add(currentUser,
                    firstField.getText().trim(), lastField.getText().trim(),
                    programField.getText().trim(), year,
                    emailField.getText().trim());
            refresh();
            clearForm();
        } catch (NumberFormatException nfe) {
            error(new com.crs.exception.ValidationException("Year must be a number"));
        } catch (CrsException ex) {
            error(ex);
        }
    }

    private void doUpdate() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return;
        }
        String studentId = (String) table.getValueAt(row, 0);
        try {
            int year = Integer.parseInt(yearField.getText().trim());
            services.studentService.update(currentUser, studentId,
                    firstField.getText().trim(), lastField.getText().trim(),
                    programField.getText().trim(), year,
                    emailField.getText().trim());
            refresh();
        } catch (NumberFormatException nfe) {
            error(new com.crs.exception.ValidationException("Year must be a number"));
        } catch (CrsException ex) {
            error(ex);
        }
    }

    private void clearForm() {
        firstField.setText(""); lastField.setText(""); programField.setText("");
        yearField.setText(""); emailField.setText("");
    }

    private void refresh() {
        Tables.clear(table);
        for (Student s : services.studentService.listAll()) {
            Tables.addRow(table, s.studentId(), s.firstName(), s.lastName(),
                    s.programme(), s.yearOfStudy(), s.email());
        }
    }

    private void error(Throwable t) {
        JOptionPane.showMessageDialog(this, t.getMessage(),
                t.getClass().getSimpleName(), JOptionPane.ERROR_MESSAGE);
    }
}
