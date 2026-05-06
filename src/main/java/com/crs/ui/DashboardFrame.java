package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.model.User;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Common scaffolding for both dashboards: header banner, tabbed content,
 * window-close logout, and a "log out" button.
 *
 * <p>Subclasses populate {@link #tabs} with the panels appropriate to their
 * role.
 */
abstract class DashboardFrame extends JFrame {

    protected final Bootstrap services;
    protected final User currentUser;
    protected final JTabbedPane tabs = new JTabbedPane();

    DashboardFrame(Bootstrap services, User currentUser, String title) {
        super(title);
        this.services = services;
        this.currentUser = currentUser;
        buildScaffold();
    }

    private void buildScaffold() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 640);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                services.auth.logout(currentUser);
            }
        });

        JPanel header = buildHeader();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(tabs,   BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(0x0B, 0x2A, 0x4A));
        panel.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel(getTitle());
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(title, BorderLayout.WEST);

        JLabel who = new JLabel(currentUser.name() + " (" + currentUser.role() + ")  ");
        who.setForeground(Color.WHITE);
        panel.add(who, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        javax.swing.JButton logout = new javax.swing.JButton("Log out");
        logout.addActionListener(e -> doLogout());
        right.add(logout);
        panel.add(right, BorderLayout.EAST);

        return panel;
    }

    protected void doLogout() {
        services.auth.logout(currentUser);
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame(services).setVisible(true));
    }

    /** Helper for subclasses: show an exception in a friendly dialog. */
    protected void showError(Throwable t) {
        JOptionPane.showMessageDialog(this, t.getMessage(),
                t.getClass().getSimpleName(), JOptionPane.ERROR_MESSAGE);
    }
}
