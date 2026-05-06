package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.exception.CrsException;
import com.crs.exception.ValidationException;
import com.crs.model.ComponentMark;
import com.crs.model.Milestone;
import com.crs.model.Recommendation;
import com.crs.model.User;
import com.crs.service.RecoveryPlanService;
import com.crs.ui.components.Tables;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Course Recovery Plan editor: failed components, recommendations, milestones, and
 * a progress bar derived from milestone completion.
 */
class RecoveryPlanPanel extends JPanel {

    private final Bootstrap services;
    private final User currentUser;

    private final JTextField studentField = new JTextField(8);
    private final JTextField courseField  = new JTextField(8);
    private final JLabel progressLabel    = new JLabel("Progress: —");

    private final JTable failedTable = new JTable(Tables.readOnlyModel(
            "Component", "Marks", "Total", "%"));
    private final JTable recTable    = new JTable(Tables.readOnlyModel(
            "ID", "Focus area", "Description", "Active"));
    private final JTable mileTable   = new JTable(Tables.readOnlyModel(
            "ID", "Week", "Description", "Task action", "Done?"));

    // recommendation form
    private final JTextField focusField = new JTextField(14);
    private final JTextField descField  = new JTextField(20);
    // milestone form
    private final JTextField weekField = new JTextField(3);
    private final JTextField mDescField = new JTextField(20);
    private final JTextField mTaskField = new JTextField(20);

    RecoveryPlanPanel(Bootstrap services, User currentUser) {
        super(new BorderLayout(8, 8));
        this.services    = services;
        this.currentUser = currentUser;
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel left  = wrapWithTitle("Failed components",         new JScrollPane(failedTable));
        JPanel right = wrapWithTitle("Recommendations",           buildRecPanel());
        JSplitPane top = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        top.setResizeWeight(0.4);
        top.setBorder(null);

        JSplitPane all = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top,
                wrapWithTitle("Milestones", buildMilestonePanel()));
        all.setResizeWeight(0.4);
        all.setBorder(null);
        add(all, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Select student & course"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Student ID"), c);
        c.gridx = 1;               p.add(studentField, c);
        c.gridx = 2;               p.add(new JLabel("Course code"), c);
        c.gridx = 3;               p.add(courseField, c);

        JButton load = new JButton("Load");
        c.gridx = 4;               p.add(load, c);
        c.gridx = 5;               p.add(progressLabel, c);
        load.addActionListener(e -> reload());
        return p;
    }

    private JPanel buildRecPanel() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.add(new JScrollPane(recTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 2, 2, 2);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Focus area"), c);
        c.gridx = 1;               form.add(focusField, c);
        c.gridx = 2;               form.add(new JLabel("Description"), c);
        c.gridx = 3;               form.add(descField, c);

        JButton add = new JButton("Add");
        JButton remove = new JButton("Remove selected");
        c.gridx = 0; c.gridy = 1; form.add(add, c);
        c.gridx = 1;               form.add(remove, c);

        add.addActionListener(e -> doAddRec());
        remove.addActionListener(e -> doRemoveRec());

        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildMilestonePanel() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.add(new JScrollPane(mileTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 2, 2, 2);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Week"), c);
        c.gridx = 1;               form.add(weekField, c);
        c.gridx = 2;               form.add(new JLabel("Description"), c);
        c.gridx = 3;               form.add(mDescField, c);
        c.gridx = 0; c.gridy = 1; form.add(new JLabel("Task action"), c);
        c.gridx = 1;               form.add(mTaskField, c);

        JButton add        = new JButton("Add");
        JButton toggle     = new JButton("Toggle done");
        JButton remove     = new JButton("Remove");
        c.gridx = 2; c.gridy = 1; form.add(add, c);
        c.gridx = 3;               form.add(toggle, c);
        c.gridx = 4;               form.add(remove, c);

        add.addActionListener(e -> doAddMilestone());
        toggle.addActionListener(e -> doToggleMilestone());
        remove.addActionListener(e -> doRemoveMilestone());

        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    // ── actions ───────────────────────────────────────────────────────

    private void reload() {
        String studentId = studentField.getText().trim();
        String courseCode = courseField.getText().trim();
        if (studentId.isEmpty() || courseCode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Provide both Student ID and Course code.");
            return;
        }
        // failed components
        Tables.clear(failedTable);
        for (ComponentMark m : services.recovery.failedComponents(studentId, courseCode)) {
            Tables.addRow(failedTable, m.componentName(), m.marksObtained(), m.totalMarks(),
                    String.format("%.1f%%", m.percentage()));
        }
        // recommendations
        Tables.clear(recTable);
        for (Recommendation r : services.recovery.listRecommendations(studentId, courseCode)) {
            Tables.addRow(recTable, r.recommendationId(), r.focusArea(), r.description(),
                    r.isActive() ? "Yes" : "No");
        }
        // milestones
        Tables.clear(mileTable);
        for (Milestone m : services.recovery.listMilestones(studentId, courseCode)) {
            Tables.addRow(mileTable, m.milestoneId(), m.studyWeek(),
                    m.description(), m.taskAction(), m.isCompleted() ? "✓" : "—");
        }
        RecoveryPlanService.ProgressSnapshot snap = services.recovery.progress(studentId, courseCode);
        progressLabel.setText(snap.total() == 0
                ? "Progress: no milestones yet"
                : "Progress: " + snap.completed() + "/" + snap.total()
                  + " (" + snap.percentage() + "%)");
    }

    private void doAddRec() {
        try {
            services.recovery.addRecommendation(currentUser,
                    studentField.getText().trim(), courseField.getText().trim(),
                    focusField.getText().trim(), descField.getText().trim());
            focusField.setText(""); descField.setText("");
            reload();
        } catch (CrsException ex) { error(ex); }
    }

    private void doRemoveRec() {
        int row = recTable.getSelectedRow();
        if (row < 0) return;
        try {
            services.recovery.removeRecommendation(currentUser, (String) recTable.getValueAt(row, 0));
            reload();
        } catch (CrsException ex) { error(ex); }
    }

    private void doAddMilestone() {
        try {
            int week = Integer.parseInt(weekField.getText().trim());
            services.recovery.addMilestone(currentUser,
                    studentField.getText().trim(), courseField.getText().trim(),
                    week, mDescField.getText().trim(), mTaskField.getText().trim());
            weekField.setText(""); mDescField.setText(""); mTaskField.setText("");
            reload();
        } catch (NumberFormatException nfe) {
            error(new ValidationException("Week must be a number"));
        } catch (CrsException ex) {
            error(ex);
        }
    }

    private void doToggleMilestone() {
        int row = mileTable.getSelectedRow();
        if (row < 0) return;
        String id = (String) mileTable.getValueAt(row, 0);
        boolean done = "✓".equals(mileTable.getValueAt(row, 4));
        try {
            services.recovery.setMilestoneCompletion(currentUser, id, !done);
            reload();
        } catch (CrsException ex) { error(ex); }
    }

    private void doRemoveMilestone() {
        int row = mileTable.getSelectedRow();
        if (row < 0) return;
        try {
            services.recovery.removeMilestone(currentUser, (String) mileTable.getValueAt(row, 0));
            reload();
        } catch (CrsException ex) { error(ex); }
    }

    private static JPanel wrapWithTitle(String title, java.awt.Component inner) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new TitledBorder(title));
        p.add(inner, BorderLayout.CENTER);
        return p;
    }

    private void error(Throwable t) {
        JOptionPane.showMessageDialog(this, t.getMessage(),
                t.getClass().getSimpleName(), JOptionPane.ERROR_MESSAGE);
    }
}
