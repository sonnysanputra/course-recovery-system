package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.exception.CrsException;
import com.crs.exception.ValidationException;
import com.crs.model.ComponentMark;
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

/** Record component-level marks. The recovery plan derives "failed components" from this data. */
class MarksPanel extends JPanel {

    private final Bootstrap services;
    private final User currentUser;

    private final JTable table = new JTable(Tables.readOnlyModel(
            "Student", "Course", "Component", "Marks", "Total", "%", "Outcome"));

    private final JTextField studentField    = new JTextField(8);
    private final JTextField courseField     = new JTextField(8);
    private final JTextField componentField  = new JTextField(14);
    private final JTextField marksField      = new JTextField(6);
    private final JTextField totalField      = new JTextField(6);

    MarksPanel(Bootstrap services, User currentUser) {
        super(new BorderLayout(8, 8));
        this.services    = services;
        this.currentUser = currentUser;
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Record component mark"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; p.add(new javax.swing.JLabel("Student ID"), c);
        c.gridx = 1;               p.add(studentField, c);
        c.gridx = 2;               p.add(new javax.swing.JLabel("Course"), c);
        c.gridx = 3;               p.add(courseField, c);
        c.gridx = 0; c.gridy = 1; p.add(new javax.swing.JLabel("Component"), c);
        c.gridx = 1;               p.add(componentField, c);
        c.gridx = 2;               p.add(new javax.swing.JLabel("Marks"), c);
        c.gridx = 3;               p.add(marksField, c);
        c.gridx = 0; c.gridy = 2; p.add(new javax.swing.JLabel("Total"), c);
        c.gridx = 1;               p.add(totalField, c);

        JButton save = new JButton("Save mark");
        c.gridx = 3; c.gridy = 2; p.add(save, c);
        save.addActionListener(e -> doSave());

        return p;
    }

    private void doSave() {
        try {
            services.auth.requirePermission(currentUser,
                    com.crs.model.enums.Permission.MANAGE_COMPONENT_MARKS);
            ComponentMark mark = new ComponentMark(
                    studentField.getText().trim(),
                    courseField.getText().trim(),
                    componentField.getText().trim(),
                    Double.parseDouble(marksField.getText().trim()),
                    Integer.parseInt(totalField.getText().trim()));
            services.markRepo.save(mark);
            refresh();
            JOptionPane.showMessageDialog(this, "Mark recorded.");
        } catch (NumberFormatException nfe) {
            error(new ValidationException("Marks and total must be numbers"));
        } catch (CrsException ex) {
            error(ex);
        }
    }

    private void refresh() {
        Tables.clear(table);
        for (ComponentMark m : services.markRepo.findAll()) {
            Tables.addRow(table, m.studentId(), m.courseCode(), m.componentName(),
                    m.marksObtained(), m.totalMarks(),
                    String.format("%.1f%%", m.percentage()),
                    m.isPassed() ? "Pass" : "Fail");
        }
    }

    private void error(Throwable t) {
        JOptionPane.showMessageDialog(this, t.getMessage(),
                t.getClass().getSimpleName(), JOptionPane.ERROR_MESSAGE);
    }
}
