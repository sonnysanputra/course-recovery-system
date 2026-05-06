package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.exception.CrsException;
import com.crs.exception.ValidationException;
import com.crs.service.ReportService;
import com.crs.ui.components.Tables;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;

/** Generate per-semester academic performance reports and export to PDF. */
class ReportPanel extends JPanel {

    private final Bootstrap services;

    private final JTextField studentField = new JTextField(8);
    private final JTextField semField     = new JTextField(2);
    private final JLabel cgpaLabel        = new JLabel("CGPA: —");

    private final JTable table = new JTable(Tables.readOnlyModel(
            "Course code", "Title", "Credits", "Grade", "Grade point"));

    ReportPanel(Bootstrap services) {
        super(new BorderLayout(8, 8));
        this.services = services;
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new TitledBorder("Build report"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Student ID"), c);
        c.gridx = 1;               form.add(studentField, c);
        c.gridx = 2;               form.add(new JLabel("Semester"), c);
        c.gridx = 3;               form.add(semField, c);

        JButton build = new JButton("Build");
        JButton export = new JButton("Export PDF");
        c.gridx = 4;               form.add(build, c);
        c.gridx = 5;               form.add(export, c);
        c.gridx = 6;               form.add(cgpaLabel, c);

        build.addActionListener(e -> doBuild());
        export.addActionListener(e -> doExport());

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private ReportService.AcademicReport currentReport() {
        try {
            int sem = Integer.parseInt(semField.getText().trim());
            return services.reports.buildReport(studentField.getText().trim(), sem);
        } catch (NumberFormatException nfe) {
            throw new ValidationException("Semester must be a number");
        }
    }

    private void doBuild() {
        try {
            ReportService.AcademicReport report = currentReport();
            Tables.clear(table);
            for (ReportService.ReportRow row : report.rows()) {
                Tables.addRow(table, row.courseCode(), row.title(),
                        row.creditHours(), row.grade(),
                        String.format("%.2f", row.gradePoint()));
            }
            cgpaLabel.setText("CGPA: " + String.format("%.2f", report.cgpa())
                    + " (" + report.totalCredits() + " credit-hours)");
        } catch (CrsException ex) {
            error(ex);
        }
    }

    private void doExport() {
        try {
            ReportService.AcademicReport report = currentReport();
            Path pdf = services.pdfReports.render(report,
                    services.dataDir.resolve("reports"));
            JOptionPane.showMessageDialog(this, "PDF saved to:\n" + pdf);
            try {
                if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(pdf.toFile());
            } catch (Exception ignored) { /* opening is best-effort */ }
        } catch (CrsException ex) {
            error(ex);
        }
    }

    private void error(Throwable t) {
        JOptionPane.showMessageDialog(this, t.getMessage(),
                t.getClass().getSimpleName(), JOptionPane.ERROR_MESSAGE);
    }
}
