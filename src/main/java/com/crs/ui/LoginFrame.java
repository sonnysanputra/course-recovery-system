package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.exception.CrsException;
import com.crs.model.User;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Login window — entry point of the GUI.
 *
 * <p>Demonstrates the new layered architecture in action: this class talks to
 * {@link com.crs.service.AuthService} only; never to a repository or a file.
 * On success it dispatches the user to a role-appropriate dashboard.
 */
public class LoginFrame extends JFrame {

    private final Bootstrap services;

    private final JTextField emailField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JCheckBox showPassword = new JCheckBox("Show password");

    public LoginFrame(Bootstrap services) {
        super("Course Recovery System — Sign in");
        this.services = services;
        buildUi();
    }

    private void buildUi() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 280);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Course Recovery System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setForeground(new Color(0x0B, 0x2A, 0x4A));

        JLabel subtitle = new JLabel("Sign in with your administrator or officer account");
        subtitle.setForeground(Color.GRAY);
        subtitle.setBorder(new EmptyBorder(2, 0, 16, 0));

        JPanel header = new JPanel();
        header.setLayout(new java.awt.GridLayout(2, 1));
        header.add(title);
        header.add(subtitle);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 4, 6, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Email"), c);
        c.gridx = 1;               form.add(emailField, c);
        c.gridx = 0; c.gridy = 1; form.add(new JLabel("Password"), c);
        c.gridx = 1;               form.add(passwordField, c);
        c.gridx = 1; c.gridy = 2; form.add(showPassword, c);

        showPassword.addActionListener(e -> {
            char echo = showPassword.isSelected() ? (char) 0 : '•';
            passwordField.setEchoChar(echo);
        });

        // Buttons
        JButton loginBtn = new JButton("Sign in");
        loginBtn.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(loginBtn);

        JButton forgotBtn = new JButton("Forgot password");
        forgotBtn.addActionListener(e -> openPasswordResetDialog());

        JPanel buttons = new JPanel();
        buttons.add(forgotBtn);
        buttons.add(loginBtn);

        root.add(header, BorderLayout.NORTH);
        root.add(form,   BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);

        // Sensible default focus
        SwingUtilities.invokeLater(emailField::requestFocusInWindow);
        emailField.setPreferredSize(new Dimension(220, 26));
    }

    private void attemptLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email and password are required",
                    "Sign in", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            User user = services.auth.login(email, password);
            openDashboardFor(user);
        } catch (CrsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Sign in failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openDashboardFor(User user) {
        JFrame dashboard = switch (user.role()) {
            case ADMIN   -> new AdminDashboardFrame(services, user);
            case OFFICER -> new OfficerDashboardFrame(services, user);
        };
        dashboard.setLocationRelativeTo(null);
        dashboard.setVisible(true);
        dispose();
    }

    private void openPasswordResetDialog() {
        new PasswordResetDialog(this, services).setVisible(true);
    }
}
