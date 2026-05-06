package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.exception.CrsException;
import com.crs.exception.ValidationException;
import com.crs.model.AssessmentComponent;
import com.crs.model.Course;
import com.crs.model.User;
import com.crs.ui.components.Tables;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Course catalogue + assessment-component editor for admins. */
class CourseManagementPanel extends JPanel {

    private final Bootstrap services;
    private final User currentUser;

    private final JTable courseTable = new JTable(Tables.readOnlyModel(
            "Code", "Title", "Credits", "Semester", "Instructor", "Capacity"));
    private final JTable componentTable = new JTable(Tables.readOnlyModel(
            "Course", "Name", "Weight %", "Total marks", "Description"));

    private final JTextField codeField       = new JTextField(8);
    private final JTextField titleField      = new JTextField(20);
    private final JTextField creditsField    = new JTextField(3);
    private final JTextField semField        = new JTextField(2);
    private final JTextField instructorField = new JTextField(14);
    private final JTextField capacityField   = new JTextField(4);

    private final JTextField compNameField   = new JTextField(14);
    private final JTextField compWeightField = new JTextField(5);
    private final JTextField compTotalField  = new JTextField(5);
    private final JTextField compDescField   = new JTextField(20);

    CourseManagementPanel(Bootstrap services, User currentUser) {
        super(new BorderLayout(8, 8));
        this.services    = services;
        this.currentUser = currentUser;
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel courseSection = new JPanel(new BorderLayout(8, 8));
        courseSection.add(new JScrollPane(courseTable), BorderLayout.CENTER);
        courseSection.add(buildCourseForm(), BorderLayout.SOUTH);

        JPanel componentSection = new JPanel(new BorderLayout(8, 8));
        componentSection.add(new JScrollPane(componentTable), BorderLayout.CENTER);
        componentSection.add(buildComponentForm(), BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, courseSection, componentSection);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        courseTable.getSelectionModel().addListSelectionListener(e -> refreshComponentsForSelection());
        refresh();
    }

    private JPanel buildCourseForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Add course"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; p.add(new javax.swing.JLabel("Code"), c);
        c.gridx = 1;               p.add(codeField, c);
        c.gridx = 2;               p.add(new javax.swing.JLabel("Title"), c);
        c.gridx = 3;               p.add(titleField, c);
        c.gridx = 0; c.gridy = 1; p.add(new javax.swing.JLabel("Credits"), c);
        c.gridx = 1;               p.add(creditsField, c);
        c.gridx = 2;               p.add(new javax.swing.JLabel("Semester"), c);
        c.gridx = 3;               p.add(semField, c);
        c.gridx = 0; c.gridy = 2; p.add(new javax.swing.JLabel("Instructor"), c);
        c.gridx = 1;               p.add(instructorField, c);
        c.gridx = 2;               p.add(new javax.swing.JLabel("Capacity"), c);
        c.gridx = 3;               p.add(capacityField, c);

        JButton add = new JButton("Add course");
        c.gridx = 3; c.gridy = 3; p.add(add, c);
        add.addActionListener(e -> doAddCourse());

        return p;
    }

    private JPanel buildComponentForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Add assessment component (to selected course)"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; p.add(new javax.swing.JLabel("Name"), c);
        c.gridx = 1;               p.add(compNameField, c);
        c.gridx = 2;               p.add(new javax.swing.JLabel("Weight %"), c);
        c.gridx = 3;               p.add(compWeightField, c);
        c.gridx = 0; c.gridy = 1; p.add(new javax.swing.JLabel("Total marks"), c);
        c.gridx = 1;               p.add(compTotalField, c);
        c.gridx = 2;               p.add(new javax.swing.JLabel("Description"), c);
        c.gridx = 3;               p.add(compDescField, c);

        JButton add = new JButton("Add component");
        c.gridx = 3; c.gridy = 2; p.add(add, c);
        add.addActionListener(e -> doAddComponent());

        return p;
    }

    private void doAddCourse() {
        try {
            Course course = new Course(
                    codeField.getText().trim(),
                    titleField.getText().trim(),
                    Integer.parseInt(creditsField.getText().trim()),
                    Integer.parseInt(semField.getText().trim()),
                    instructorField.getText().trim(),
                    Integer.parseInt(capacityField.getText().trim()));
            services.courseService.addCourse(currentUser, course);
            clearCourseForm();
            refresh();
        } catch (NumberFormatException nfe) {
            error(new ValidationException("Credits, semester, and capacity must be integers"));
        } catch (CrsException ex) {
            error(ex);
        }
    }

    private void doAddComponent() {
        String code = selectedCourseCode();
        if (code == null) return;
        try {
            AssessmentComponent comp = new AssessmentComponent(
                    code,
                    compNameField.getText().trim(),
                    Double.parseDouble(compWeightField.getText().trim()),
                    Integer.parseInt(compTotalField.getText().trim()),
                    compDescField.getText().trim());
            services.courseService.addComponent(currentUser, comp);
            compNameField.setText(""); compWeightField.setText("");
            compTotalField.setText("");  compDescField.setText("");
            refreshComponentsForSelection();
        } catch (NumberFormatException nfe) {
            error(new ValidationException("Weight and total-marks must be numbers"));
        } catch (CrsException ex) {
            error(ex);
        }
    }

    private String selectedCourseCode() {
        int row = courseTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a course first.");
            return null;
        }
        return (String) courseTable.getValueAt(row, 0);
    }

    private void clearCourseForm() {
        codeField.setText(""); titleField.setText(""); creditsField.setText("");
        semField.setText(""); instructorField.setText(""); capacityField.setText("");
    }

    private void refresh() {
        Tables.clear(courseTable);
        for (Course c : services.courseService.listCourses()) {
            Tables.addRow(courseTable, c.courseCode(), c.title(),
                    c.creditHours(), c.semester(), c.instructor(), c.capacity());
        }
        Tables.clear(componentTable);
    }

    private void refreshComponentsForSelection() {
        Tables.clear(componentTable);
        String code = (courseTable.getSelectedRow() < 0) ? null
                : (String) courseTable.getValueAt(courseTable.getSelectedRow(), 0);
        if (code == null) return;
        for (AssessmentComponent ac : services.courseService.listComponents(code)) {
            Tables.addRow(componentTable, ac.courseCode(), ac.name(),
                    ac.weightPercent(), ac.totalMarks(), ac.description());
        }
    }

    private void error(Throwable t) {
        JOptionPane.showMessageDialog(this, t.getMessage(),
                t.getClass().getSimpleName(), JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(900, 600);
    }
}
