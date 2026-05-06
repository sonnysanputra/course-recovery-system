package com.crs;

import com.crs.ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point. Boots the DI container, then shows the login window. */
public final class App {

    private App() { /* not instantiable */ }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // System L&F is a nicety, not a requirement; default L&F is fine.
        }

        Bootstrap services = new Bootstrap();
        SwingUtilities.invokeLater(() -> new LoginFrame(services).setVisible(true));
    }
}
