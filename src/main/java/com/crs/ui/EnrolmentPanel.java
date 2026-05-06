package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.exception.CrsException;
import com.crs.exception.ValidationException;
import com.crs.model.Enrolment;
import com.crs.model.User;
import com.crs.model.enums.Grade;
import com.crs.ui.components.Tables;

import javax.swing.JButton;
import javax.swing.JComboBox;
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

/** Enrol students and award final grades. Enforces the Course Retrieval Policy via the service. */
class EnrolmentPanel extends JPanel {

    private final Bootstrap services;
    private final User currentUser;

    private final JTable table = new JTable(Tables.readOnlyModel(
            "Student", "Course", "Attempt", "Status", "Final grade"));

    private final JTextField studentField = new JTextField(8);
    private final JTextField courseField  = new JTextField(8);
    private final JTextField attemptField = new JTextField(3);
    private final JComboBox<Grade> gradeBox = new JComboBox<>(Grade.values());

    EnrolmentPanel(Bootstrap services, User currentUser) {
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
        p.setBorder(new TitledBorder("Enrol & grade"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; p.add(new javax.swing.JLabel("Student ID"), c);
        c.gridx = 1;               p.add(studentField, c);
        c.gridx = 2;               p.add(new javax.swing.JLabel("Course code"), c);
        c.gridx = 3;               p.add(courseField, c);

        JButton enrol = new JButton("Enrol");
        c.gridx = 4;               p.add(enrol, c);
        enrol.addActionListener(e -> doEnrol());

        c.gridx = 0; c.gridy = 1; p.add(new javax.swing.JLabel("Attempt #"), c);
        c.gridx = 1;               p.add(attemptField, c);
        c.gridx = 2;               p.add(new javax.swing.JLabel("Final grade"), c);
        c.gridx = 3;               p.add(gradeBox, c);

        JButton grade = new JButton("Record grade");
        c.gridx = 4;               p.add(grade, c);
        grade.addActionListener(e -> doGrade());

        return p;
    }

    private void doEnrol() {
        try {
            services.enrolment.enrol(currentUser,
                    studentField.getText().trim(), courseField.getText().trim());
            refresh();
        } catch (CrsException ex) {
            error(ex);
        }
    }

    private void doGrade() {
        try {
            int attempt = Integer.parseInt(attemptField.getText().trim());
            services.enrolment.recordFinalGrade(currentUser,
                    studentField.getText().trim(), courseField.getText().trim(),
                    attempt, (Grade) gradeBox.getSelectedItem());
            refresh();
        } catch (NumberFormatException nfe) {
            error(new ValidationException("Attempt must be a number"));
        } catch (CrsException ex) {
            error(ex);
        }
    }

    private void refresh() {
        Tables.clear(table);
        for (Enrolment e : services.enrolmentRepo.findAll()) {
            Tables.addRow(table, e.studentId(), e.courseCode(),
                    e.attemptNumber(), e.status(),
                    e.finalGrade().map(Grade::label).orElse(""));
        }
    }

    private void error(Throwable t) {
        JOptionPane.showMessageDialog(this, t.getMessage(),
                t.getClass().getSimpleName(), JOptionPane.ERROR_MESSAGE);
    }
}
