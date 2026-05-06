package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.service.EligibilityService;
import com.crs.ui.components.Tables;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Eligibility check & enrolment shortlist.
 *
 * <p>Defaults to listing only the ineligible students — the brief's headline
 * requirement. Toggle to see everyone.
 */
class EligibilityPanel extends JPanel {

    private final Bootstrap services;
    private final JTable table = new JTable(Tables.readOnlyModel(
            "Student ID", "Name", "Programme", "CGPA", "Failed", "Eligible", "Reason"));
    private final JCheckBox showAll = new JCheckBox("Show all students (not just ineligible)");

    EligibilityPanel(Bootstrap services) {
        super(new BorderLayout(8, 8));
        this.services = services;
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refresh());
        south.add(showAll);
        south.add(refresh);
        add(south, BorderLayout.SOUTH);

        showAll.addActionListener(e -> refresh());
        refresh();
    }

    private void refresh() {
        Tables.clear(table);
        List<EligibilityService.EligibilityReport> reports =
                showAll.isSelected()
                        ? services.eligibility.reportForAll()
                        : services.eligibility.ineligibleStudents();
        for (EligibilityService.EligibilityReport r : reports) {
            Tables.addRow(table,
                    r.student().studentId(),
                    r.student().fullName(),
                    r.student().programme(),
                    String.format("%.2f", r.cgpa()),
                    r.failedCourseCount(),
                    r.eligible() ? "Yes" : "No",
                    r.reason());
        }
    }
}
