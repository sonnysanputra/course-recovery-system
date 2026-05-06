package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.repository.AuditLogRepository;
import com.crs.ui.components.Tables;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Read the binary login/logout audit log. Demonstrates the binary-file requirement. */
class AuditPanel extends JPanel {

    private final Bootstrap services;
    private final JTable table = new JTable(Tables.readOnlyModel(
            "Timestamp (UTC)", "Event", "User ID"));

    AuditPanel(Bootstrap services) {
        super(new BorderLayout(8, 8));
        this.services = services;
        setBorder(new EmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refresh());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(refresh);
        add(south, BorderLayout.SOUTH);

        refresh();
    }

    private void refresh() {
        Tables.clear(table);
        for (AuditLogRepository.Entry e : services.auditRepo.readAll()) {
            Tables.addRow(table, e.timestamp(), e.event(), e.userId());
        }
    }
}
