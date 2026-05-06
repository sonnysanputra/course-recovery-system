package com.crs.ui.components;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Tiny helpers for working with non-editable {@link JTable} instances. */
public final class Tables {

    private Tables() {}

    public static DefaultTableModel readOnlyModel(String... columnNames) {
        return new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    public static DefaultTableModel modelOf(JTable table) {
        return (DefaultTableModel) table.getModel();
    }

    public static void clear(JTable table) {
        modelOf(table).setRowCount(0);
    }

    public static void addRow(JTable table, Object... values) {
        modelOf(table).addRow(values);
    }
}
