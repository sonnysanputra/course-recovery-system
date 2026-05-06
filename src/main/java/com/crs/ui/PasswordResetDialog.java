package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.exception.CrsException;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Self-service password reset.
 *
 * <p>Two-step flow: request a token, then submit the token plus a new password.
 * In dry-run email mode the token is also printed to {@code data/email_outbox.log},
 * so a developer can grab it from there.
 */
public class PasswordResetDialog extends JDialog {

    private final Bootstrap services;
    private final JTextField emailField = new JTextField(22);
    private final JTextField tokenField = new JTextField(8);
    private final JPasswordField newPwField = new JPasswordField(16);

    public PasswordResetDialog(JFrame owner, Bootstrap services) {
        super(owner, "Reset password", true);
        this.services = services;
        buildUi();
    }

    private void buildUi() {
        setSize(420, 260);
        setLocationRelativeTo(getOwner());

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(14, 14, 14, 14));

        root.add(new JLabel("Step 1: enter your email and request a token. "
                + "Step 2: enter the token + a new password."),
                BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Email"), c);
        c.gridx = 1;               form.add(emailField, c);

        JButton requestBtn = new JButton("Send token");
        c.gridx = 2;               form.add(requestBtn, c);

        c.gridx = 0; c.gridy = 1; form.add(new JLabel("Token"), c);
        c.gridx = 1;               form.add(tokenField, c);
        c.gridx = 0; c.gridy = 2; form.add(new JLabel("New password"), c);
        c.gridx = 1;               form.add(newPwField, c);

        JButton submitBtn = new JButton("Reset password");
        c.gridx = 1; c.gridy = 3; form.add(submitBtn, c);

        requestBtn.addActionListener(e -> requestToken());
        submitBtn.addActionListener(e -> submitNewPassword());

        root.add(form, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void requestToken() {
        String email = emailField.getText().trim();
        try {
            String token = services.passwordReset.issueToken(email);
            services.email.sendPasswordResetToken(email, token);
            JOptionPane.showMessageDialog(this,
                    "Reset token sent. In development (dry-run mode) the token is "
                            + "also written to data/email_outbox.log.",
                    "Token sent", JOptionPane.INFORMATION_MESSAGE);
        } catch (CrsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Could not send token", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void submitNewPassword() {
        String email = emailField.getText().trim();
        String token = tokenField.getText().trim();
        String pw = new String(newPwField.getPassword());
        try {
            services.passwordReset.consumeToken(email, token, pw);
            JOptionPane.showMessageDialog(this, "Password updated. You can now sign in.",
                    "Done", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (CrsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Reset failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
